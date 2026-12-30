"""Makes the data for the exercise The same birthday: births_per_day.csv, in
exercises/src/main/resources/data/united-states/social-security-administration.

    python3 tools/births.py

You need Python 3.9 or newer, and nothing else.
"""
import collections
import csv
import datetime
import io
import pathlib
import urllib.request

DATA = (pathlib.Path(__file__).parent.parent
        / "exercises/src/main/resources/data/united-states/social-security-administration")
SOURCE = "https://raw.githubusercontent.com/fivethirtyeight/data/master/births/US_births_2000-2014_SSA.csv"


def download():
    request = urllib.request.Request(SOURCE, headers={"User-Agent": "education-exercise-builder/1.0"})
    with urllib.request.urlopen(request) as answer:
        return list(csv.DictReader(io.StringIO(answer.read().decode("utf-8"))))


def main():
    rows = download()
    births = collections.Counter()
    dates = set()
    for row in rows:
        date = datetime.date(int(row["year"]), int(row["month"]), int(row["date_of_month"]))
        assert date.isoweekday() == int(row["day_of_week"]), f"{date} is another day of the week"
        dates.add(date)
        births[date.month, date.day] += int(row["births"])
    days = (datetime.date(2015, 1, 1) - datetime.date(2000, 1, 1)).days
    assert len(rows) == len(dates) == days, "A day is missing, or it is there twice"

    lines = ["# Babies born in the United States on every day of the year, in 2000 to 2014 together: see SOURCE.md.",
             "# On every line: month, day, number of babies. 29 February was there only four times."]
    lines += [f"{month}, {day}, {births[month, day]}" for month, day in sorted(births)]
    DATA.mkdir(parents=True, exist_ok=True)
    file = DATA / "births_per_day.csv"
    file.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(file.name, len(births), "days,", sum(births.values()), "babies,", file.stat().st_size, "bytes")


if __name__ == "__main__":
    main()
