#!/usr/bin/env python3
"""Validate every $ref across the split OpenAPI files resolves to a real target."""
import os
import sys
import yaml

OUT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "openapi")
FILES = ["merchant-api.yaml", "common.yaml"] + [
    f for f in os.listdir(OUT)
    if f.endswith(".yaml") and f not in ("merchant-api.yaml", "common.yaml", "openapi.yaml")
]

cache = {}


def load(name):
    if name not in cache:
        with open(os.path.join(OUT, name), encoding="utf-8") as f:
            cache[name] = yaml.safe_load(f)
    return cache[name]


def unesc(tok):
    return tok.replace("~1", "/").replace("~0", "~")


def resolve(doc, pointer):
    node = doc
    for raw in pointer.lstrip("#/").split("/"):
        if raw == "":
            continue
        tok = unesc(raw)
        if not isinstance(node, dict) or tok not in node:
            return False
        node = node[tok]
    return True


errors = []


def walk(node, current):
    if isinstance(node, dict):
        for k, v in node.items():
            if k == "$ref" and isinstance(v, str):
                if v.startswith("#"):
                    target_file, pointer = current, v
                else:
                    fpart, _, pointer = v.partition("#")
                    target_file = os.path.basename(fpart)
                    pointer = "#" + pointer
                try:
                    doc = load(target_file)
                except FileNotFoundError:
                    errors.append("%s: missing file -> %s" % (current, v))
                    continue
                if not resolve(doc, pointer):
                    errors.append("%s: dangling -> %s" % (current, v))
            else:
                walk(v, current)
    elif isinstance(node, list):
        for x in node:
            walk(x, current)


for name in FILES:
    walk(load(name), name)

total = sum(1 for _ in FILES)
if errors:
    print("FAIL: %d broken refs across %d files" % (len(errors), total))
    for e in errors:
        print("  " + e)
    sys.exit(1)
print("OK: all $refs resolve across %d files" % total)
