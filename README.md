texin
=====

[![Maven Central](https://img.shields.io/maven-central/v/com.itelg/texin.svg?label=maven-central)](https://search.maven.org/artifact/com.itelg/texin)
[![Release](https://github.com/julian-eggers/texin/actions/workflows/release.yml/badge.svg)](https://github.com/julian-eggers/texin/actions/workflows/release.yml)
[![Nightly build](https://github.com/julian-eggers/texin/actions/workflows/nightly.yml/badge.svg)](https://github.com/julian-eggers/texin/actions/workflows/nightly.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=julian-eggers_texin&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=julian-eggers_texin)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=julian-eggers_texin&metric=coverage)](https://sonarcloud.io/summary/new_code?id=julian-eggers_texin)

With Texin you have to implement only one reader to process different spreadsheet-files

Missing values at the end of a row are empty strings, so you can still look them up by header.
Extra cells have an empty header. Use `Row.getCells()` to read them by position because
`Row.getCellsAsMap()` keeps only the last value for each repeated header.

#### Maven
```xml
<dependency>
  <groupId>com.itelg</groupId>
  <artifactId>texin</artifactId>
  <version>1.0.0</version>
</dependency>
