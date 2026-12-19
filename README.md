# Talend tContextInput
A Talend component which simplifies the context load and make it much better transparent and comfortable.
Please refer to the documentation: https://github.com/jlolling/talendcomp_tContextInput/blob/master/doc/tContextInput.pdf


Java 17 is required since version 5.3 (Talend 8 or [Talaxie](https://talaxie.github.io/)).

## Values in the properties files

The values are converted into the type of the context variable. If this is not possible, the component fails and names the variable.

* **Integer, Double, BigDecimal**: the whole value must be a number with a dot as decimal separator, commas are only accepted as thousands separators. For Integer decimals are cut off.
* **Long, Short, Float, BigInteger**: as in Java, without thousands separators.
* **Date**: optional with the pattern in front (`dd.MM.yyyy;25.12.2024`), otherwise common patterns are tried. Ambiguous dates like `04/05/2024` are read as month/day/year. A time zone after the time (`Z`, `+01:00`, `@Europe/Berlin`) is respected, without one the time zone of the job is used.
* An empty value is null.

## Release notes

### 5.3
* Java 17 is now required.
* **Changed behaviour:** values which are not a number (e.g. `abc`, `12abc` or `1,5`) now cause an error for Integer, Double and BigDecimal variables instead of null or a wrong number.
* **Changed behaviour:** numbers out of the range of an Integer now cause an error instead of a wrong number.
* **Changed behaviour:** dates are parsed strictly. `25/12/2024` is no longer read as month 25, a two-digit year no longer leads to the year 24, and the pattern of one variable no longer influences other variables.
* **Changed behaviour:** `2024-12-25 12:30` is read as hours and minutes instead of minutes and seconds, the time of `2024-12-25T10:15:30` is no longer lost, and a time zone is respected.
* commons-io updated from 2.11.0 to 2.14.0 (security fix).
* The error message contains the reason and is available as return value `ERROR_MESSAGE`.
