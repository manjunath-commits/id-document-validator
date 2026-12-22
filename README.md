# ID Document Validator

A Java command-line tool that reads the machine-readable zone (MRZ), the lines of `<<<` text at the bottom of a passport or ID card. It extracts the holder's details and checks whether the text is consistent.

## What it does

- Reads passports (2 lines of 44 characters) and ID cards (3 lines of 30)
- Recalculates the check digits to catch typing mistakes and edited fields
- Reports expired documents
- Rejects text with the wrong length, characters or dates

It checks the text only. It can't prove that a document is genuine.

## Run it

Needs Java 17 or newer. There are no other dependencies.

```
javac -d out src/mrz/*.java test/mrz/*.java
java -cp out mrz.Main samples/passport.txt samples/tampered.txt
java -cp out mrz.ValidatorTest
```

## How it works

| Class | Job |
|---|---|
| `DocumentValidator` | Picks the right parser for the text |
| `MrzParser` | Abstract class with the steps every format shares |
| `PassportParser`, `IdCardParser` | Know where each field sits in their format |
| `CheckDigit` | The 7-3-1 check digit calculation |
| `Document`, `Result` | Immutable records that hold the output |

The format follows ICAO Doc 9303. All sample data is made up.

## Limits

- Visas and the older two-line ID card format are not supported
- ID card numbers longer than 9 characters are not supported
