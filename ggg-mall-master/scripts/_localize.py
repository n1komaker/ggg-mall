# -*- coding: utf-8 -*-
"""本机 ggg 环境本地化：批量替换 IP / 域名 / Session / 品牌文案"""
from pathlib import Path
import re

root = Path(__file__).resolve().parents[1]
exts = {".yml", ".yaml", ".properties", ".java", ".conf", ".html", ".js", ".xml", ".md", ".vue", ".txt"}
skip_dirs = {"target", "node_modules", ".git", "dist"}

# 品牌文案替换顺序：先长后短，避免半截替换
BRAND_REPLACEMENTS = [
    ("ggg商城", "ggg商城"),
    ("GGG商城", "ggg商城"),
    ("ggg商城", "ggg商城"),
    ("gggmall.com", "ggg.com"),
    ("gggmall", "gggmall"),
]


def iter_files():
    for p in root.rglob("*"):
        if not p.is_file():
            continue
        if any(s in p.parts for s in skip_dirs):
            continue
        # 跳过本脚本自身目录外的大静态库
        if p.suffix.lower() not in exts:
            continue
        yield p


def replace_in_file(path: Path, transforms):
    try:
        text = path.read_text(encoding="utf-8")
    except UnicodeDecodeError:
        text = path.read_text(encoding="utf-8", errors="ignore")
    orig = text
    for old, new in transforms:
        text = text.replace(old, new)
    if text != orig:
        path.write_text(text, encoding="utf-8")
        return True
    return False


def main():
    # 1) IP
    ip_files = []
    for p in iter_files():
        if replace_in_file(p, [("192.168.56.100", "192.168.181.131")]):
            ip_files.append(str(p.relative_to(root)))
    print(f"[IP] changed {len(ip_files)} files")

    # 2) Domain + session cookie
    domain_transforms = [
        ("ggg.com", "ggg.com"),  # 覆盖 *.ggg.com 与 domainName
        ("gggsession", "gggsession"),
    ]
    domain_files = []
    for p in iter_files():
        # 跳过纯包名相关？ggg.com 不会出现在 com.ggg 包声明里（包是 com.ggg.mall）
        # 但 ValidationMessages 里可能有 com.ggg.common — 不含 ggg.com
        if replace_in_file(p, domain_transforms):
            domain_files.append(str(p.relative_to(root)))
    print(f"[DOMAIN] changed {len(domain_files)} files")

    # 3) Branding（模板为主，仍全量扫一遍）
    brand_files = []
    for p in iter_files():
        if replace_in_file(p, BRAND_REPLACEMENTS):
            brand_files.append(str(p.relative_to(root)))
    print(f"[BRAND] changed {len(brand_files)} files")

    # 校验残留
    leftovers_ip = []
    leftovers_ggg_com = []
    leftovers_session = []
    for p in iter_files():
        try:
            t = p.read_text(encoding="utf-8", errors="ignore")
        except Exception:
            continue
        rel = str(p.relative_to(root))
        if "192.168.56.100" in t:
            leftovers_ip.append(rel)
        # ggg.com 作为域名残留；排除 com.ggg 包名误报：只查带点的域名形态
        if re.search(r"(?<![A-Za-z0-9_])ggg\.com", t) or "auth.ggg." in t:
            leftovers_ggg_com.append(rel)
        if "gggsession" in t:
            leftovers_session.append(rel)

    print(f"[CHECK] leftover IP: {len(leftovers_ip)}")
    for x in leftovers_ip[:20]:
        print("  IP", x)
    print(f"[CHECK] leftover ggg.com domain: {len(leftovers_ggg_com)}")
    for x in leftovers_ggg_com[:30]:
        print("  DOM", x)
    print(f"[CHECK] leftover gggsession: {len(leftovers_session)}")
    print("DONE")


if __name__ == "__main__":
    main()
