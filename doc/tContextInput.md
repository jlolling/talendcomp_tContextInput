# tContextInput

Talend component that loads context variables from properties files and shows which variable got its value from which file.

> **Applies to:** component version 5.3 (`pom.xml`), code state December 2026.

## Contents

1. [How it works](#how-it-works)
2. [Installation](#installation)
3. [Quick start](#quick-start)
4. [Basic settings](#basic-settings)
5. [Advanced settings](#advanced-settings)
6. [Properties files](#properties-files)
7. [Type conversion](#type-conversion)
8. [Placeholders](#placeholders)
9. [File includes](#file-includes)
10. [Passwords](#passwords)
11. [Child jobs](#child-jobs)
12. [Output flow](#output-flow)
13. [Return values and error handling](#return-values-and-error-handling)
14. [Migrating from version 5.2 and older](#migrating-from-version-52-and-older)
15. [Known limitations](#known-limitations)
16. [Troubleshooting](#troubleshooting)

## How it works

1. **Load:** the properties files are read in the order of the file filters. If a variable is in more than one file, the last one wins.
2. **Set:** every context variable of the job that is in one of the files gets the value from the file, converted into its type. The other variables keep their value.
3. **Output:** the optional output flow lists all variables of the job and of the files with their value and source file.

Variables of the files that are not configured in the job are available with `context.getProperty("name")`.

## Installation

- The component needs a Talend Studio and a job runtime with **Java 17** (Talend 8 or [Talaxie](https://talaxie.github.io/)).
- Download the component from the [Releases](https://github.com/jlolling/talendcomp_tContextInput/releases) of the project, or build it with `mvn clean install` (folder `target/components/tContextInput`).
- Copy the folder `tContextInput` into the user component folder of your Studio. It contains the component and its libraries.
- After a restart the component is in the palette under **Misc**.

## Quick start

1. Configure the context variables of the job as usual, for example `db_host` (String) and `db_port` (Integer).
2. Create a properties file `/data/config/my_job.properties`:

   ```properties
   db_host=dbserver1
   db_port=5432
   ```

3. Place a `tContextInput` in the job and start it with *OnComponentOk* from a `tPrejob`, so the variables are set before the other subjobs start.
4. Activate **Load context properties files**.
5. Add a line to **Context property file filters and locations**: `"/data/config/my_job.properties"`.
6. Optional: connect a `tLogRow` with *Row* > *Context variables* to see the loaded values.

![Job with the settings and the schema of the output flow](tContextInput_settings.png)

The screenshot shows an older version: *Decrypt passwords* was labelled *Encrypt passwords*, and some options are missing.

## Basic settings

The column *Input* names the kind of field:

| Input | Meaning |
|---|---|
| **Java code** (type) | Text field. The content is put into the generated job code as a Java expression of the given type: text in double quotes (`"/data/config/"`). Job variables (`jobName`, `contextStr`), `globalMap` values and method calls are possible. |
| **Check box** | On or off. |
| **Table** | Rows with own columns. |

Check boxes are fixed when the job code is generated and cannot be set by a context variable.

| Setting (UI label) | Internal name | Input | Default | Description |
|---|---|---|---|---|
| Schema context variables | `SCHEMA_CONTEXT_VARIABLES` | Schema | fixed | Schema of the output flow. See [Output flow](#output-flow). |
| Load context properties files | `LOAD_CONTEXT_FILES` | Check box | off | On: loads the files. Off: the component only lists the variables of the job. |
| Prevent embedded jobs from loading if already loaded | `LOAD_SINGLETON` | Check box | on | After this component has loaded the files, no other `tContextInput` in the same JVM loads files. See [Child jobs](#child-jobs). |
| Force loading, even if the parent job has already done the loading | `FORCE_LOADING` | Check box | off | Loads the files also if another `tContextInput` prevents it. |

The following settings are only visible with *Load context properties files*:

| Setting (UI label) | Internal name | Input | Default | Description |
|---|---|---|---|---|
| Context property file filters and locations | `CONTEXT_FILE_FILTERS` | Table | empty | The files to load, see [File filters](#file-filters). |
| Apply value replacements also to the file filters | `APPLY_REPLACEMENTS_TO_FILTER` | Check box | off | Replaces the [placeholders](#placeholders) also in the file filters. |
| Decrypt passwords | `DECRYPT_PASSWORDS` | Check box | off | See [Passwords](#passwords). |
| Set Master Password | `SET_MASTER_PASSWORD` | Check box | off | Uses an own key for the decryption. |
| Master Password | `MASTER_PASSWORD` | Password | empty | Only with *Set Master Password*: the key. |
| Enable using Talend internal password decryption | `ENABLE_TALEND_INTERNAL_PW_DECRYPTION` | Check box | off | Only with *Decrypt passwords*: also decrypts values starting with `enc:`. |
| Allow file includes (property values are pointing to files or directories) | `ALLOW_FILE_INCLUDES` | Check box | off | See [File includes](#file-includes). |
| Pattern to identify file include keys | `FILE_INCLUDE_KEY_PATTERN` | Java code (String) | `"^file_*"` | Only with *Allow file includes*: regular expression for the names of the include variables. |

These settings are always visible and only affect the output flow:

| Setting (UI label) | Internal name | Input | Default | Description |
|---|---|---|---|---|
| Print only variables of this job | `PRINT_ONLY_FOR_CURR_JOB` | Check box | off | Only variables that are configured in the job. |
| Print only prompt variables | `PRINT_ONLY_PROMPT` | Check box | off | Only variables that are marked as prompt. |

### File filters

| Path and wild-card file filter | Files |
|---|---|
| `"/data/config/my_job.properties"` | Exactly this file |
| `"/data/config/"` | **All** files of the directory, whatever their extension is, without sub directories |
| `"/data/config/*.properties"` | All matching files of the directory. `*` and `?` are possible in the file name, upper and lower case make no difference. |
| `"/data/" + jobName + "/*.properties"` | Directory with the name of the job |

- The filters are used in the order of the table. Put general files first and special files last, because the last value wins.
- The order of the files within **one** filter is not defined. Do not rely on it if the files contain the same variables.
- **Ignore missing files** off: the component fails if a filter finds no file. A filter that is `null` or empty is always skipped.

## Advanced settings

| Setting (UI label) | Internal name | Input | Default | Description |
|---|---|---|---|---|
| Replacements in values | `PARAM_REPLACEMENT` | Table | empty | Placeholders and their values, see [Placeholders](#placeholders). |

## Properties files

The files are Java properties files:

```properties
# comment
db_host=dbserver1
path=c:\\data
city=K\u00f6ln
start_date=dd.MM.yyyy;25.12.2024
```

- The encoding is **ISO-8859-1**. Other characters are written as `\uXXXX`.
- A backslash is written twice.
- An empty value (`name=`) is an empty text for String variables and null for all other types.

## Type conversion

The values are converted into the type of the context variable. If this is not possible, the component fails and names the variable.

| Type | Accepted values |
|---|---|
| String, File, Directory, Password | Every text |
| Integer | Number with a dot as decimal separator, commas only as thousands separators (`1,234`). Decimals are cut off. Numbers out of the range are errors. |
| Double, BigDecimal | Number with a dot as decimal separator, commas only as thousands separators (`1,234.5`). `1,5` is an error. |
| Long, Short | Integer number without thousands separators |
| Float | Number with a dot as decimal separator, without thousands separators |
| Boolean | true: `true`, `1`, `yes`, `y`, `ja`, `j`, `oui`, `sí`, `да`, `ok`, `x`; false: `false`, `0`, `no`, `n`, `nein`, `non`, `нет`. Upper and lower case make no difference, every other value is an error. |
| Date | See [Dates](#dates) |
| Object | The text |

### Dates

A date can have its pattern in front, separated by a semicolon. This is also the format Talend itself uses:

```properties
start_date=dd.MM.yyyy HH:mm:ss;25.12.2024 10:15:30
```

Without a pattern, or if the value does not fit to it, common patterns are tried, for example `yyyy-MM-dd`, `dd.MM.yyyy`, `MM/dd/yyyy`, `dd/MM/yyyy` and `yyyyMMdd`. Month names are expected in English. Impossible dates (month 25, 31st of February) are errors.

- **Ambiguous dates:** `04/05/2024` is read as 5th of April. Use a pattern to avoid this.
- **Time:** can follow the date after a space or `T`, with or without seconds: `2024-12-25 12:30`, `2024-12-25T10:15:30`.
- **Time zone:** can follow the time: `Z`, `UTC`, `GMT`, `+01:00`, `+0100`, `+01` or `@Europe/Berlin`. Without one the time zone of the job is used.

## Placeholders

Placeholders are texts in the values that are replaced after loading. They are configured in the advanced settings:

| Column | Description |
|---|---|
| Placeholders | Java code (String): the text to replace, for example `"{env}"`. There is no fixed syntax, every text is possible. |
| Replacements | Java code (String): the new text, for example `contextStr`. `null` is replaced by an empty text. |
| Change Value Case | *No Change*, *Convert to Upper Case* or *Convert to Lower Case* for the replacement |

With `"{env}"` and the context *test* `db_name=sales_{env}` becomes `sales_test`.

With *Apply value replacements also to the file filters* the placeholders work in the paths too: `"/data/config/{env}/*.properties"`.

In values that are configured in the job and not loaded from a file, the placeholders are only replaced in the output flow and in `context.getProperty("name")`, **not** in `context.name`.

## File includes

A variable in a properties file can refer to further files:

```properties
file_database=database.properties
file_common=../common/
```

With *Allow file includes* and the pattern `"^file_"` both variables are includes.

- The path is relative to the directory of the current file. An absolute path works for an existing file or directory, but not with wildcards.
- Wildcards are possible in relative paths.
- Included files are loaded after the other variables of the current file, so their values win.
- Included files can contain includes themselves. Two files must not include each other, the job then fails.
- *Ignore missing files* of the file filter is also used for its includes.
- The include variables are not loaded as context variables.
- The pattern is a regular expression and finds also parts of the name, upper and lower case make no difference. The default `^file_*` means `file` followed by any number of `_`, so it also matches `filename`. Use `"^file_"` if you have such variables.

## Passwords

With *Decrypt passwords* the values of all variables whose name contains `pass` are decrypted:

| Value | Decryption |
|---|---|
| Starts with `enc:` | Only with *Enable using Talend internal password decryption*: as Talend Studio stores passwords in its own context files. You can copy these values into your properties file. |
| Other values | Simple encryption of older Talend versions, or with the own *Master Password* |

**A value that cannot be decrypted is used unchanged**, without a message. So unencrypted passwords work too, but a wrong key is only noticed when the login fails.

**Master password:** needs at least 8 characters, only the first 8 are used. It is valid for all `tContextInput` in the JVM and must be set before the first password is decrypted. Set it in the first `tContextInput` of the job hierarchy.

> **Security:** the simple encryption uses DES, without a master password even with a commonly known key. It only protects against reading at a glance. Protect the files with file permissions and never publish them.

## Child jobs

Put a `tContextInput` into every job. With *Prevent embedded jobs from loading if already loaded* only the first job loads the files, and the child jobs use the variables they get from the parent job (*Transmit whole context* in `tRunJob`). Started alone, for example for a test, the child job loads the files itself.

The lock is valid for the whole JVM and is not released at the end of the job. If several independent jobs run in one JVM (for example as a service), activate *Force loading* or switch the option off.

## Output flow

The flow *Context variables* contains one row per variable, sorted by name:

| Column | Type | Description |
|---|---|---|
| `VAR_NAME` | String | Name of the variable |
| `VAR_VALUE` | String | Value as text. If the name contains `pass` or `secret`, it is always `********`. |
| `ORIGINAL_VAR_VALUE` | String | Not filled |
| `CONFIGURED_IN_CURR_JOB` | Boolean | true if the variable is configured in this job |
| `IS_PROMPT` | Boolean | true if the variable is marked as prompt |
| `SOURCE_FILE` | String | The file with the final value. Empty if the value does not come from a file. |

Values of confidential variables with other names (for example `api_key` or `token`) are written in plain text.

## Return values and error handling

| Name | Type | Available | Description |
|---|---|---|---|
| `CONTEXT_LOADED` | Boolean | after | true if files were loaded. false if no file was found or another `tContextInput` has already loaded them. Not set without *Load context properties files*. |
| `ERROR_MESSAGE` | String | after | The message if loading the files or the conversion of a value failed. |
| `NB_LINE` | Integer | after | Not set |

Read them with `((Boolean) globalMap.get("tContextInput_1_CONTEXT_LOADED"))`.

Every error stops the job at this component; there is no *Die on error* option.

## Migrating from version 5.2 and older

Version 5.3 no longer changes wrong values silently. Check these points in the properties files:

- Decimal numbers with a comma: `1,5` was read as `15` and is now an error.
- Integer, Double and BigDecimal values with other characters (`12abc`) are now errors.
- Dates are read strictly, and their time zone is respected.
- Java 17 is required.

All changes are in the [release notes](../README.md#release-notes).

## Known limitations

- Context variables of the types *Character* and *List Of Value* are not supported: with *Load context properties files* the job does not compile.
- `NB_LINE` and the column `ORIGINAL_VAR_VALUE` are not filled.
- Absolute include paths with wildcards are treated as relative paths.

## Troubleshooting

| Message or effect | Cause and solution |
|---|---|
| `File filter: ... does not find files and is configured as do not ignore missing files` | No file matches the filter. Check the path, or activate *Ignore missing files*. |
| `Error loading value from context variable: ...: Cannot convert: "..." into a number` | The value in the file is not a number, for example with a decimal comma. |
| `... into Integer, the value is out of range` | Use the type Long. |
| `... cannot be parsed to a boolean` | Use one of the values in [Type conversion](#type-conversion). |
| The job does not compile: `Object cannot be converted to Character` or `String` | The job has a variable of the type *Character* or *List Of Value*. Use String. |
| A variable keeps its old value | The name in the file differs (upper and lower case), a later file contains another value, or another `tContextInput` has already loaded the files (`CONTEXT_LOADED` is false). |
| Login fails with a decrypted password | The master password is wrong, shorter than 8 characters or set too late, or the name of the variable does not contain `pass`. |
| Wrong special characters | The file is not encoded in ISO-8859-1. |
