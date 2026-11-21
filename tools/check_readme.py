"""Validate project pages and their matching, metadata-free screenshot galleries."""
import json
import re
from html import unescape
from pathlib import Path
from urllib.parse import unquote, urlsplit
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
WIDE_SCREEN = 'docs/screenshots/studio/dashboard-wide.png'
checked = 0
galleries = []
for name in ('README.md', 'README.en.md'):
    text = (ROOT / name).read_text(encoding='utf-8')
    if re.search(r'(?<![A-Za-z])[A-Za-z]:[\\/]|file://', text):
        raise RuntimeError(name + ' contains a machine-local path')
    targets = re.findall(r'\]\(([^)]+)\)', text)
    images = re.findall(r'<img\s+[^>]*src="([^"]+)"[^>]*>', text)
    if images[:1] != [WIDE_SCREEN]:
        raise RuntimeError(name + ' must open its gallery with the wide Android dashboard')
    if len(images) < 8 or len(set(images)) != len(images):
        raise RuntimeError(name + ' needs the wide screenshot and at least seven distinct phone screens')
    galleries.append(images)
    for target in targets + images:
        target = unescape(target).strip('<>')
        if urlsplit(target).scheme or target.startswith('#'):
            continue
        path = (ROOT / unquote(target.split('#', 1)[0])).resolve()
        if not path.is_relative_to(ROOT) or not path.is_file():
            raise RuntimeError(f'Broken local link in {name}: {target}')
        checked += 1
if galleries[0] != galleries[1]:
    raise RuntimeError('The English and Russian galleries must show the same screens')
images = galleries[0]
phone_sizes = set()
wide_size = None
for target in images:
    with Image.open(ROOT / target) as picture:
        picture.verify()
    with Image.open(ROOT / target) as picture:
        if picture.info:
            raise RuntimeError('Gallery image contains metadata: ' + target)
        if target == WIDE_SCREEN:
            if picture.width / picture.height < 1.25:
                raise RuntimeError('Dashboard screenshot must use a landscape aspect ratio')
            wide_size = picture.size
        else:
            if picture.width >= picture.height:
                raise RuntimeError('Expected a portrait phone capture: ' + target)
            phone_sizes.add(picture.size)
if len(phone_sizes) != 1:
    raise RuntimeError('Phone screenshot gallery must be uniformly sized')
print(json.dumps({'local_links_valid': True, 'links_checked': checked,
                  'gallery_images': len(images), 'phone_sizes': sorted(phone_sizes),
                  'wide_size': wide_size,
                  'no_machine_local_paths': True, 'image_metadata_absent': True}))
