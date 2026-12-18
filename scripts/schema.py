"""Exporte le modèle physique MySQL dans docs/schema.png. Exécuter depuis la racine du dépôt."""
from collections import defaultdict
from io import BytesIO
from pathlib import Path

import pymupdf
import pymysql
from reportlab.pdfgen import canvas

secret = dict(line.split("=", 1) for line in Path(".env").read_text().splitlines())
tables = defaultdict(list)
with pymysql.connect(host="127.0.0.1", port=33316, user="gestion",
                     password=secret["MYSQL_PASSWORD"], database="reseau_dvd") as db:
    with db.cursor() as cur:
        cur.execute("""
            SELECT TABLE_NAME, COLUMN_NAME,
              IF(DATA_TYPE='enum', 'enum', COLUMN_TYPE), COLUMN_KEY, IS_NULLABLE
            FROM information_schema.columns WHERE table_schema=DATABASE()
            ORDER BY TABLE_NAME, ORDINAL_POSITION""")
        for table, col, typ, key, null in cur:
            tables[table].append((col, typ, key, null))
        cur.execute("""
            SELECT TABLE_NAME, COLUMN_NAME, REFERENCED_TABLE_NAME
            FROM information_schema.key_column_usage
            WHERE table_schema=DATABASE() AND REFERENCED_TABLE_NAME IS NOT NULL""")
        fk = {(table, col): parent for table, col, parent in cur}
        cur.execute("""
            SELECT TABLE_NAME, GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX SEPARATOR ', ')
            FROM information_schema.statistics
            WHERE table_schema=DATABASE() AND NON_UNIQUE=0 AND INDEX_NAME <> 'PRIMARY'
            GROUP BY TABLE_NAME, INDEX_NAME""")
        uniques = dict(cur)

# Le diagramme se lit de la clé étrangère (point) vers la clé référencée (flèche).
positions = {
    "acteur": (0, 45), "film_acteur": (1, 45), "film": (2, 45),
    "film_categorie": (3, 45), "categorie": (4, 45),
    "adhesion": (0, 160), "boutique": (1, 160), "offre": (2, 160),
    "exemplaire": (3, 160), "client": (0, 315), "affectation": (1, 262),
    "employe": (1, 372), "operation_dvd": (3, 315), "paiement": (4, 315)
}
assert set(positions) == set(tables), "Vérifier le placement des tables"
assert len(fk) == 15
W, H, BW = 768, 449, 136
flux = BytesIO()
doc = canvas.Canvas(flux, pagesize=(W, H), invariant=True)
doc.setTitle("Schéma physique de reseau_dvd")
doc.setAuthor("AlGASSIMOU BAH")
doc.setStrokeGray(0)
doc.setFillGray(0)
doc.translate(0, H)

def texte(x, y, valeur, taille=8, police="Helvetica", droite=False):
    doc.setFont(police, taille)
    (doc.drawRightString if droite else doc.drawString)(x, -y, valeur)

def dimensions(table):
    col, y = positions[table]
    hauteur = 22 + 10.6 * len(tables[table]) + (15 if table in uniques else 0)
    return 72 + 156 * col, y, hauteur

def lien(points):
    doc.setLineWidth(.7)
    for (x, y), (xx, yy) in zip(points, points[1:]):
        doc.line(x, -y, xx, -yy)
    x, y = points[0]
    doc.circle(x, -y, 1.65, fill=1, stroke=0)
    (x1, y1), (x2, y2) = points[-2:]
    dx, dy = (x2>x1)-(x2<x1), (y2>y1)-(y2<y1)
    for signe in [-1, 1]:
        doc.line(x2, -y2, x2-dx*4+signe*dy*2.5, -y2+dy*4+signe*dx*2.5)

for (table, champ), parent in sorted(fk.items()):
    x, y, h = dimensions(table)
    a, b, k = dimensions(parent)
    if table == "operation_dvd" and parent == "client":
        points = [(x, y+h/2), (x, 441), (a, 441), (a, b+k/2)]
    elif table == "operation_dvd" and parent == "affectation":
        points = [(x-BW/2, b+11), (a+BW/2, b+11)]
    elif x == a:
        sens = 1 if b > y else -1
        points = [(x, y+sens*h/2), (a, b-sens*k/2)]
    else:
        assert y == b, (table, parent)
        sens = 1 if a > x else -1
        points = [(x+sens*BW/2, y), (a-sens*BW/2, b)]
    lien(points)

for table, colonnes in tables.items():
    x, y, h = dimensions(table)
    x -= BW/2
    y -= h/2
    doc.setLineWidth(.65)
    doc.rect(x, -y-h, BW, h)
    texte(x+6, y+11.8, table, 9.6, "Helvetica-Bold")
    doc.setLineWidth(.38)
    doc.line(x, -y-16, x+BW, -y-16)
    for n, (col, typ, key, null) in enumerate(colonnes):
        ligne = y+26.4+n*10.6
        cle = ("P" if key == "PRI" else "") + ("E" if (table, col) in fk else "")
        texte(x+4, ligne, cle, 6.7, "Helvetica-Bold")
        texte(x+16, ligne, col+(" ?" if null == "YES" else ""))
        texte(x+BW-5, ligne, typ, 7.4, "Helvetica", True)
    if table in uniques:
        doc.line(x, -y-h+15, x+BW, -y-h+15)
        texte(x+5, y+h-5, "Unique ("+uniques[table]+")", 7.65, "Helvetica-Oblique")

for i, (cle, nom) in enumerate([("P", "Clé primaire"), ("E", "Clé étrangère"),
                                 ("?", "Valeur facultative")]):
    texte(635, 136+i*15, cle, 8, "Helvetica-Bold")
    texte(652, 136+i*15, nom, 8.5)
lien([(636, 182), (651, 182)])
texte(657, 185, "Table référencée", 8.5)
doc.showPage()
doc.save()

# Export en niveaux de gris, sans transparence, pour l'impression du rapport.
with pymupdf.open(stream=flux.getvalue(), filetype="pdf") as modele:
    image = modele[0].get_pixmap(dpi=360, colorspace=pymupdf.csGRAY, alpha=False)
    image.save("docs/schema.png")
