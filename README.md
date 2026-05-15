# Most Active Cookie - Java

Command-line program that prints the most active cookie for a given UTC date.

## Run

```sh
./most_active_cookie cookie_log.csv -d 2018-12-09
```

The wrapper script builds the Maven project if the jar is not present, then runs
the command-line program.

## Test

```sh
mvn test
```

## Build

```sh
mvn package
java -jar target/most-active-cookie-1.0.0.jar cookie_log.csv -d 2018-12-09
```

## Design Notes

- The production code uses only the Java standard library.
- JUnit is used only for tests, which the prompt allows.
- `MostActiveCookie` handles command-line parsing and output.
- `CookieLogProcessor` owns the CSV reading and cookie-counting behavior.
- The `-d` argument is treated as a UTC date in `YYYY-MM-DD` format.
- Cookie timestamps are compared with `timestamp.substring(0, 10)` so local
  machine timezone settings cannot change the result.
