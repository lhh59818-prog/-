# uiautomator 화면 정보에서 글자(또는 설명)가 맞는 요소의 가운데 좌표를 출력
import re, sys, xml.etree.ElementTree as ET
want = sys.argv[2]
root = ET.parse(sys.argv[1]).getroot()
nodes = list(root.iter("node"))
def find(exact):
    for n in nodes:
        for attr in ("text", "content-desc"):
            v = n.get(attr) or ""
            if (v == want) if exact else (want in v):
                return n
for exact in (True, False):
    n = find(exact)
    if n is not None:
        x1, y1, x2, y2 = map(int, re.findall(r"\d+", n.get("bounds")))
        print((x1 + x2) // 2, (y1 + y2) // 2)
        sys.exit(0)
sys.exit(1)
