import os
import glob
import re

directory = r'c:\Users\amara\Downloads\project_1\SmartMuseumExplorer_Updated\frontend\src\main\java\com\museum\frontend\controller'

theme_replacements = [
    (r'private static final String BG_PARCHMENT = ".*";', 'private static final String BG_PARCHMENT = "#0F172A";'),
    (r'private static final String BG_CARD = ".*";', 'private static final String BG_CARD = "#1E293B";'),
    (r'private static final String BG_CARD_HOVER = ".*";', 'private static final String BG_CARD_HOVER = "#334155";'),
    (r'private static final String GOLD = ".*";', 'private static final String GOLD = "#38BDF8";'),
    (r'private static final String GOLD_LIGHT = ".*";', 'private static final String GOLD_LIGHT = "#7DD3FC";'),
    (r'private static final String SEPIA_DARK = ".*";', 'private static final String SEPIA_DARK = "#94A3B8";'),
    (r'private static final String TEXT_CREAM = ".*";', 'private static final String TEXT_CREAM = "#F8FAFC";'),
    (r'private static final String TEXT_MUTED = ".*";', 'private static final String TEXT_MUTED = "#94A3B8";'),
    (r'private static final String BORDER_GOLD = ".*";', 'private static final String BORDER_GOLD = "#334155";'),
]

font_replacements = [
    (r"'Cinzel', 'Georgia', serif", r"'Segoe UI', 'Roboto', 'Helvetica', sans-serif"),
    (r"'Playfair Display', 'Georgia', serif", r"'Segoe UI', 'Roboto', 'Helvetica', sans-serif"),
    (r"'Georgia', serif", r"'Segoe UI', 'Roboto', 'Helvetica', sans-serif"),
    (r'#F3E8FF', '#0284C7'),
    (r'#5B21B6', '#FFFFFF'),
    (r'#F8F9FA', '#0F172A'),
    (r'#F0F4FA', '#0B1120'),
    (r'#D1E3F8', '#1E293B'),
    (r'#DC2626', '#EF4444'), # Red
    (r'#059669', '#10B981'), # Green
    (r'#f5e6c8', '#1E293B'),
    (r'#E2E8F0', '#334155'),
    (r'#EAF4FF', '#0EA5E9'),
]

for filepath in glob.glob(os.path.join(directory, '*.java')):
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    for pattern, replacement in theme_replacements:
        content = re.sub(pattern, replacement, content)

    for pattern, replacement in font_replacements:
        content = re.sub(pattern, replacement, content)

    content = re.sub(r'ColorAdjust\s+\w+\s*=\s*new\s+ColorAdjust\(\);\s*(?:\w+\.set[A-Za-z]+\([^)]+\);\s*)*imageView\.setEffect\(\w+\);', '', content)
    content = re.sub(r'imageView\.setEffect\([a-zA-Z0-9_]+\);', '', content)

    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(content)

print('Updated theme in all controllers!')
