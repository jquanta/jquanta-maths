# The births for every day of the year

- **What:** how many babies were born in the United States on every day of the year, in the years 2000 to 2014 together: `births_per_day.csv`
- **Made by:** the Social Security Administration of the United States counted them. The news site FiveThirtyEight put the numbers in [one file](https://github.com/fivethirtyeight/data/tree/master/births)
- **License:** CC BY 4.0. The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "U.S. births from 2000 to 2014, Social Security Administration, collected by FiveThirtyEight, CC BY 4.0"
- **From:** [US_births_2000-2014_SSA.csv](https://github.com/fivethirtyeight/data/blob/master/births/US_births_2000-2014_SSA.csv), downloaded on 30 December 2026
- **What we changed:** the program [births.py](../../../../../../../tools/births.py) adds up the 15 years, so there is one line for every day of the year. It leaves out the years and the days of the week. We didn't correct anything.
- **Good to know:** there are 62,187,024 babies on 366 lines. 29 February was there only four times: in 2000, 2004, 2008 and 2012. These are babies from one country, and in another country the busy days can be different.
