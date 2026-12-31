import argparse
from pathlib import Path
from xml.etree import ElementTree


LEVELS = {"error": "error", "warning": "warning", "info": "notice"}


def escape_data(value):
    return value.replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")


def escape_property(value):
    return escape_data(value).replace(":", "%3A").replace(",", "%2C")


def main():
    parser = argparse.ArgumentParser(description="Publish Checkstyle findings as GitHub Actions annotations.")
    parser.add_argument("report", type=Path)
    args = parser.parse_args()

    report = ElementTree.parse(args.report).getroot()
    if report.tag != "checkstyle":
        raise ValueError(f"Expected a Checkstyle report, got <{report.tag}>")

    repository = Path.cwd().resolve()
    count = 0
    for source_file in report.findall("file"):
        source_path = (repository / source_file.attrib["name"]).resolve()
        path = source_path.relative_to(repository).as_posix()
        for finding in source_file.findall("error"):
            level = LEVELS[finding.attrib["severity"]]
            line = int(finding.attrib["line"])
            column = int(finding.get("column", "0"))
            rule = finding.attrib["source"].rsplit(".", 1)[-1]
            properties = [f"file={escape_property(path)}", f"line={line}", f"title=Checkstyle {escape_property(rule)}"]
            if column > 0:
                properties.append(f"col={column}")
            print(f"::{level} {','.join(properties)}::{escape_data(finding.attrib['message'])}")
            count += 1

    print(f"Published {count} Checkstyle annotations.")


if __name__ == "__main__":
    main()
