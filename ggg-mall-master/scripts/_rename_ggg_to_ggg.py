# -*- coding: utf-8 -*-
"""
将 ggg-mall-master 中所有 ggg 重命名为 ggg：
1) 文本：com.ggg -> com.ggg，GGG -> GGG，ggg -> ggg（谨慎）
2) 目录：任意路径段 /ggg/ -> /ggg/（含 Java 包路径）
3) 根目录：ggg-mall-master -> ggg-mall-master
"""
from __future__ import annotations

import os
import re
import shutil
from pathlib import Path

SRC_ROOT = Path(r"E:\mall-project\ggg-mall-master")
DST_ROOT = Path(r"E:\mall-project\ggg-mall-master")

SKIP_DIR_NAMES = {"target", "node_modules", ".git", "dist", ".idea", ".svn"}
TEXT_EXTS = {
    ".java", ".xml", ".yml", ".yaml", ".properties", ".html", ".js", ".vue",
    ".md", ".txt", ".json", ".conf", ".css", ".sql", ".factories", ".imports",
    ".gradle", ".gitignore", ".ps1", ".py", ".sh", ".bat", ".cmd", ".iml",
}


def should_skip(path: Path) -> bool:
    return any(part in SKIP_DIR_NAMES for part in path.parts)


def transform_text(text: str) -> str:
    # 顺序很重要：先处理长/精确模式
    reps = [
        ("com.ggg.", "com.ggg."),
        ("com.ggg", "com.ggg"),  # 边界情况
        ("ggg学院", "ggg学院"),
        ("ggg", "ggg"),
        ("GGG", "GGG"),
        ("Ggg", "Ggg"),
        ("ggg", "ggg"),
    ]
    for old, new in reps:
        text = text.replace(old, new)
    return text


def transform_rel_path(rel: str) -> str:
    # 路径段中的 ggg / GGG
    parts = rel.replace("\\", "/").split("/")
    out = []
    for p in parts:
        if p == "ggg":
            out.append("ggg")
        elif p == "GGG":
            out.append("GGG")
        elif p == "Ggg":
            out.append("Ggg")
        elif "ggg" in p.lower():
            # 文件名/目录名含 ggg：ggg-mall -> ggg-mall
            p2 = p.replace("GGG", "GGG").replace("Ggg", "Ggg").replace("ggg", "ggg")
            out.append(p2)
        else:
            out.append(p)
    return "/".join(out)


def copy_and_transform():
    if not SRC_ROOT.exists():
        # 可能已经改过名
        alt = DST_ROOT
        if alt.exists():
            print(f"SRC already moved? using {alt}")
            return "already"
        raise SystemExit(f"missing {SRC_ROOT}")

    if DST_ROOT.exists():
        print(f"Removing existing {DST_ROOT}")
        shutil.rmtree(DST_ROOT)

    file_count = 0
    text_changed = 0
    for dirpath, dirnames, filenames in os.walk(SRC_ROOT):
        # prune
        dirnames[:] = [d for d in dirnames if d not in SKIP_DIR_NAMES]
        src_dir = Path(dirpath)
        for name in filenames:
            src = src_dir / name
            if should_skip(src):
                continue
            rel = src.relative_to(SRC_ROOT).as_posix()
            new_rel = transform_rel_path(rel)
            dst = DST_ROOT / new_rel
            dst.parent.mkdir(parents=True, exist_ok=True)

            if src.suffix.lower() in TEXT_EXTS or src.name in {
                "Dockerfile", "Jenkinsfile", "Makefile", "hosts.snippet"
            }:
                try:
                    raw = src.read_text(encoding="utf-8")
                except UnicodeDecodeError:
                    raw = src.read_text(encoding="utf-8", errors="ignore")
                new = transform_text(raw)
                if new != raw:
                    text_changed += 1
                dst.write_text(new, encoding="utf-8")
            else:
                shutil.copy2(src, dst)
            file_count += 1

    print(f"copied files={file_count}, text_changed={text_changed}")
    print(f"DST={DST_ROOT}")
    return "ok"


def remove_old_root():
    if SRC_ROOT.exists() and DST_ROOT.exists() and SRC_ROOT.resolve() != DST_ROOT.resolve():
        print(f"Removing old root {SRC_ROOT}")
        shutil.rmtree(SRC_ROOT)


def verify():
    leftovers = []
    for p in DST_ROOT.rglob("*"):
        if not p.is_file() or should_skip(p):
            continue
        # path leftover
        if re.search(r"(^|[/\\])ggg([/\\]|$)", str(p), re.I):
            leftovers.append(("path", str(p)))
            continue
        if p.suffix.lower() not in TEXT_EXTS:
            continue
        try:
            t = p.read_text(encoding="utf-8", errors="ignore")
        except Exception:
            continue
        # 允许 gggmall 等；找独立 ggg
        if re.search(r"(?i)(?<!g)ggg(?!g)", t):
            # 过滤误报：注释里说明“原 ggg”之类？仍算残留
            leftovers.append(("content", str(p.relative_to(DST_ROOT))))
    # 也检查 com/ggg 目录是否还在
    for p in DST_ROOT.rglob("ggg"):
        if p.is_dir() and "target" not in p.parts:
            leftovers.append(("dir", str(p.relative_to(DST_ROOT))))

    print(f"leftover_hits={len(leftovers)}")
    for kind, path in leftovers[:40]:
        print(f"  [{kind}] {path}")
    return leftovers


if __name__ == "__main__":
    status = copy_and_transform()
    if status == "ok":
        remove_old_root()
    left = verify()
    print("DONE" if not left else "DONE_WITH_LEFTOVERS")
