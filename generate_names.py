#!/usr/bin/env python3
"""
Generates properties files for varp and varbit names.
Fetches the RuneLite gameval ID files from GitHub.

Run from the project root directory:
    python3 generate_names.py
"""

import re
import os
import urllib.request

VARPLAYER_URL = "https://raw.githubusercontent.com/runelite/runelite/refs/heads/master/runelite-api/src/main/java/net/runelite/api/gameval/VarPlayerID.java"
VARBIT_URL = "https://raw.githubusercontent.com/runelite/runelite/refs/heads/master/runelite-api/src/main/java/net/runelite/api/gameval/VarbitID.java"

# Output relative to this script's location
SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
OUTPUT_DIR = os.path.join(SCRIPT_DIR, "src", "main", "resources", "com", "varpinspector")

PATTERN = re.compile(r'public static final int ([A-Z_0-9]+) = (\d+);')

def fetch_and_parse_ids(url):
    """Fetch and parse ID constants from a URL."""
    print(f"Fetching {url}...")
    with urllib.request.urlopen(url) as response:
        content = response.read().decode('utf-8')

    ids = {}
    for line in content.split('\n'):
        match = PATTERN.search(line)
        if match:
            name, value = match.groups()
            ids[int(value)] = name
    return ids

def generate_properties_file(ids, output_path):
    """Generate a properties file with ID to name mappings."""
    with open(output_path, 'w') as f:
        for id_val in sorted(ids.keys()):
            name = ids[id_val]
            f.write(f"{id_val}={name}\n")

    print(f"Generated {output_path} with {len(ids)} entries")

def main():
    varp_ids = fetch_and_parse_ids(VARPLAYER_URL)
    print(f"Found {len(varp_ids)} varp IDs")

    varbit_ids = fetch_and_parse_ids(VARBIT_URL)
    print(f"Found {len(varbit_ids)} varbit IDs")

    os.makedirs(OUTPUT_DIR, exist_ok=True)

    generate_properties_file(varp_ids, os.path.join(OUTPUT_DIR, "varp_names.properties"))
    generate_properties_file(varbit_ids, os.path.join(OUTPUT_DIR, "varbit_names.properties"))

    print("Done!")

if __name__ == "__main__":
    main()