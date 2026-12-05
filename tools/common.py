"""Shared helpers for the TOPIK-study data tools."""
import csv
import hashlib
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DATA = ROOT / "data"
RAW = ROOT / "raw"  # gitignored download cache (see tools/fetch_sources.py)

# krdict language names (Korean, as used in the dump) -> our directory names.
KRDICT_LANGS = {
    "영어": "english",
    "일본어": "japanese",
    "중국어": "chinese",
    "베트남어": "vietnamese",
    "몽골어": "mongolian",
    "아랍어": "arabic",
    "러시아어": "russian",
    "프랑스어": "french",
    "스페인어": "spanish",
    "타이어": "thai",
    "인도네시아어": "indonesian",
}

BAND_EN = {"초급": "beginner", "중급": "intermediate", "고급": "advanced", "없음": "none"}


def L(x):
    """krdict JSON gives a dict for one item and a list for many."""
    if x is None:
        return []
    return x if isinstance(x, list) else [x]


def feats(node):
    if not isinstance(node, dict):
        return {}
    return {f["att"]: f.get("val", "") for f in L(node.get("feat")) if "att" in f}


def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as fh:
        for chunk in iter(lambda: fh.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def write_csv(path, header, rows):
    path = Path(path)
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="") as fh:
        w = csv.writer(fh, lineterminator="\n")
        w.writerow(header)
        w.writerows(rows)


def read_csv(path):
    with open(path, encoding="utf-8", newline="") as fh:
        return list(csv.DictReader(fh))


_HEAD = re.compile(r"^(.*?)(\d{2})?$", re.S)


def split_headword(token):
    """'가격02' -> ('가격', '2'); '가게' -> ('가게', '0'); '나00' -> ('나', '0')."""
    token = token.strip()
    m = _HEAD.match(token)
    word, num = m.group(1), m.group(2)
    return word, str(int(num)) if num else "0"


def split_tokens(cell):
    """NIKL cells like '무조건02/무조건01' or '아홉째02∙아홉째01/아홉째03' -> list of tokens."""
    return [t.strip() for t in re.split(r"[/∙·]", cell) if t.strip()]
