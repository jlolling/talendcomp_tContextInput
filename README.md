# Talend component tContextInput

Loads context variables from properties files and shows which variable got its value from which file. File filters with wildcards, includes, placeholders and encrypted passwords are supported, and child jobs can share the loaded variables.

![Example job](doc/tContextInput_settings.png)

## Documentation

- [tContextInput](doc/tContextInput.md): settings, properties files, type conversion, placeholders, includes, passwords, child jobs, troubleshooting

## Compatibility

The component works with Talend Studio and with [Talaxie](https://talaxie.github.io/) ([talaxie.deilink.fr](https://talaxie.deilink.fr)), the open source alternative to Talend Studio.
Since version 5.3 it needs a Studio and job runtime with Java 17 (Talend 8 or Talaxie).

## Build and tests

```bash
mvn clean install       # test, assemble the component into target/components
```

- `TestContextLoad`, `TestFileFilterConfig`: loading the files, test data in `src/test/resources/context`.
- `TestTypeUtil`: conversion of the values.
- `TestTemplates`: translates and compiles the javajet templates and generates them with the default settings ([mock-talend-javajet](https://github.com/jlolling/mock-talend-javajet)).
- `TestTemplatesGenerated`: generates the job code from the real templates, compiles and runs it.

## Release notes

### 5.3
* Java 17 is now required.
* **Changed behaviour:** values which are not a number (e.g. `abc`, `12abc` or `1,5`) now cause an error for Integer, Double and BigDecimal variables instead of null or a wrong number.
* **Changed behaviour:** numbers out of the range of an Integer now cause an error instead of a wrong number.
* **Changed behaviour:** dates are parsed strictly. `25/12/2024` is no longer read as month 25, a two-digit year no longer leads to the year 24, and the pattern of one variable no longer influences other variables.
* **Changed behaviour:** `2024-12-25 12:30` is read as hours and minutes instead of minutes and seconds, the time of `2024-12-25T10:15:30` is no longer lost, and a time zone is respected.
* commons-io updated from 2.11.0 to 2.14.0 (security fix).
* The error message contains the reason and is available as return value `ERROR_MESSAGE`.
