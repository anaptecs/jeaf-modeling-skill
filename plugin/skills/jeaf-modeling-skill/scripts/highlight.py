"""Highlights a control in a screenshot of JEAF Modeling Assistant.

Usage: python3 highlight.py <screenshot> "<element>" [--out <directory>]
       python3 highlight.py <screenshot> --list

The positions of the controls are in ../screenshots/screenshots.json. With Pillow the result is a PNG, without it an
SVG that embeds the screenshot. The path of the created file is printed.
"""
import base64
import json
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
SCREENSHOTS = os.path.join(HERE, '..', 'screenshots')
COLOR = (230, 40, 40)
PADDING = 6
WIDTH = 5


def load(name):
    with open(os.path.join(SCREENSHOTS, 'screenshots.json'), encoding='utf-8') as f:
        index = json.load(f)
    if name not in index:
        sys.exit('Unknown screenshot %s, known: %s' % (name, ', '.join(sorted(index))))
    return index[name]


def find(info, element):
    for key, value in info['elements'].items():
        if key.lower() == element.lower():
            return key, value['box']
    sys.exit('Unknown element "%s", known: %s' % (element, ', '.join(info['elements'])))


def frame(info, box):
    x, y, w, h = box
    return (max(0, x - PADDING), max(0, y - PADDING),
            min(info['width'] - 1, x + w + PADDING), min(info['height'] - 1, y + h + PADDING))


def with_pillow(source, target, rect):
    from PIL import Image, ImageDraw
    image = Image.open(source).convert('RGBA')
    shade = Image.new('RGBA', image.size, (0, 0, 0, 90))
    ImageDraw.Draw(shade).rectangle(rect, fill=(0, 0, 0, 0))
    image = Image.alpha_composite(image, shade)
    ImageDraw.Draw(image).rounded_rectangle(rect, radius=8, outline=COLOR + (255,), width=WIDTH)
    image.convert('RGB').save(target)


def with_svg(source, target, info, rect):
    with open(source, 'rb') as f:
        data = base64.b64encode(f.read()).decode('ascii')
    x1, y1, x2, y2 = rect
    w, h = info['width'], info['height']
    svg = ('<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="0 0 {w} {h}">'
           '<image width="{w}" height="{h}" href="data:image/png;base64,{data}"/>'
           '<path fill="black" fill-opacity="0.35" fill-rule="evenodd" '
           'd="M0 0H{w}V{h}H0Z M{x1} {y1}V{y2}H{x2}V{y1}Z"/>'
           '<rect x="{x1}" y="{y1}" width="{rw}" height="{rh}" rx="8" fill="none" '
           'stroke="rgb{c}" stroke-width="{sw}"/></svg>').format(
        w=w, h=h, data=data, x1=x1, y1=y1, x2=x2, y2=y2, rw=x2 - x1, rh=y2 - y1, c=COLOR, sw=WIDTH)
    with open(target, 'w', encoding='utf-8') as f:
        f.write(svg)


def main(args):
    if len(args) < 2:
        sys.exit(__doc__)
    name = args[0]
    info = load(name)
    if args[1] == '--list':
        for key, value in info['elements'].items():
            print('%s: %s' % (key, value.get('description', '')))
        return
    out = args[args.index('--out') + 1] if '--out' in args else '.'
    key, box = find(info, args[1])
    rect = frame(info, box)
    source = os.path.join(SCREENSHOTS, name)
    base = os.path.join(out, '%s-%s' % (os.path.splitext(name)[0], re.sub(r'[^a-z0-9]+', '-', key.lower()).strip('-')))
    try:
        target = base + '.png'
        with_pillow(source, target, rect)
    except ImportError:
        target = base + '.svg'
        with_svg(source, target, info, rect)
    print(target)


if __name__ == '__main__':
    main(sys.argv[1:])
