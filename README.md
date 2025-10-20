# Duplicate File Finder

A fast and efficient Java application to find duplicate files using SHA-256 content hashing. Available as both a command-line tool and graphical interface.

## Features

- **Content-Based Detection**: Uses SHA-256 hashing for accurate duplicate detection
- **Multi-threaded Processing**: Parallel file hashing for optimal performance
- **Multiple Interfaces**: Both CLI and GUI available
- **Flexible Reporting**: Export results as Console, CSV, JSON, or interactive HTML
- **Smart Scanning**: Groups files by size before hashing for efficiency
- **Customizable Filters**: Filter by file size, extensions, and hidden files
- **Progress Tracking**: Real-time progress updates during scanning

## Requirements

- Java 17 or higher
- Maven 3.6+ (for building from source)

## Quick Start

### Build the Project

```bash
cd duplicate-finder
mvn clean package
```

This creates two executables:
- `target/duplicate-finder-cli.jar` - Command-line interface
- `target/duplicate-finder-gui.jar` - Graphical interface

### CLI Usage

**Basic scan with console output:**
```bash
java -jar target/duplicate-finder-cli.jar /path/to/directory
```

**Scan multiple directories:**
```bash
java -jar target/duplicate-finder-cli.jar /path/dir1 /path/dir2 /path/dir3
```

**Export to CSV:**
```bash
java -jar target/duplicate-finder-cli.jar -f csv -o duplicates.csv /path/to/directory
```

**Export to HTML report:**
```bash
java -jar target/duplicate-finder-cli.jar -f html -o report.html /path/to/directory
```

**Export to JSON:**
```bash
java -jar target/duplicate-finder-cli.jar -f json -o data.json /path/to/directory
```

### GUI Usage

Launch the graphical interface:
```bash
java -jar target/duplicate-finder-gui.jar
```

Or using Maven:
```bash
mvn javafx:run
```

## CLI Options

```
Usage: duplicate-finder [OPTIONS] <directories>...

Options:
  -f, --format <format>      Output format: console, csv, json, html
                            (default: console)
  -o, --output <file>        Output file path (required for csv/json/html)
  -t, --threads <n>          Number of threads for parallel processing
                            (default: CPU cores)
  --min-size <bytes>         Minimum file size to include
  --max-size <bytes>         Maximum file size to include
  -e, --extensions <list>    Comma-separated file extensions to include
                            (e.g., .jpg,.png,.pdf)
  --include-hidden          Include hidden files and directories
  -v, --verbose             Enable verbose output
  -h, --help                Show help message
  -V, --version             Show version information

Examples:
  # Scan directory with default settings
  java -jar duplicate-finder-cli.jar /home/user/Documents

  # Scan only image files, export as HTML
  java -jar duplicate-finder-cli.jar -e .jpg,.png,.gif -f html -o report.html /home/user/Pictures

  # Scan large files only (>10MB), use 8 threads
  java -jar duplicate-finder-cli.jar --min-size 10485760 -t 8 /media/videos

  # Scan with verbose output
  java -jar duplicate-finder-cli.jar -v /path/to/scan
```

## Output Formats

### Console Output
Formatted text with ANSI colors showing:
- Scan statistics (files, duplicates, wasted space)
- Duplicate groups with file paths
- Summary information

### CSV Export
Spreadsheet-compatible format with columns:
- Group ID
- Hash
- File Path
- File Size (bytes)
- File Size (formatted)
- Last Modified
- Group Size
- Wasted Space

### JSON Export
Structured JSON with:
- Metadata (timestamp, version)
- Statistics object
- Duplicate groups array
- File details for each duplicate

### HTML Report
Interactive HTML report with:
- Visual statistics cards
- Sortable duplicate groups
- Color-coded file listings
- Responsive design
- Professional styling

## Architecture

### Core Components

```
duplicate-finder/
├── core/
│   ├── DuplicateDetector.java  # Main detection engine
│   ├── FileScanner.java         # Recursive directory scanning
│   ├── FileHasher.java          # SHA-256 hashing
│   └── ScanResult.java          # Results container
├── model/
│   ├── FileInfo.java            # File metadata
│   ├── DuplicateGroup.java      # Group of duplicates
│   └── ScanStatistics.java      # Scan metrics
├── reports/
│   ├── ConsoleReporter.java     # Console output
│   ├── CsvReporter.java         # CSV generation
│   ├── JsonReporter.java        # JSON generation
│   └── HtmlReporter.java        # HTML report generation
├── cli/
│   └── CliMain.java            # Command-line interface
└── gui/
    └── GuiMain.java            # JavaFX GUI
```

### Detection Process

1. **File Scanning**: Recursively scan directories with configurable filters
2. **Size Grouping**: Group files by size (optimization - different sizes can't be duplicates)
3. **Parallel Hashing**: Compute SHA-256 hashes using thread pool
4. **Duplicate Detection**: Group files with identical hashes
5. **Report Generation**: Format results in selected output format

### Performance Optimization

- **Size Pre-filtering**: Only hash files with matching sizes
- **Multi-threading**: Parallel hashing across CPU cores
- **Buffered I/O**: Efficient file reading (8KB buffers)
- **Smart Progress**: Minimal overhead progress reporting

## GUI Features

The JavaFX interface provides:

- **Directory Selection**: Add/remove multiple directories
- **Configuration Options**: Thread count, hidden files toggle
- **Real-time Progress**: Progress bar and status updates
- **Results Display**: Formatted results viewer
- **Export Options**: One-click export to CSV, JSON, or HTML
- **Statistics**: Summary of duplicates found and space wasted

## Examples

### Find Duplicate Images

```bash
java -jar duplicate-finder-cli.jar \
  -e .jpg,.jpeg,.png,.gif \
  -f html \
  -o image-duplicates.html \
  ~/Pictures
```

### Find Large Duplicate Videos

```bash
java -jar duplicate-finder-cli.jar \
  --min-size 104857600 \
  -e .mp4,.mkv,.avi \
  -f csv \
  -o video-duplicates.csv \
  /media/videos
```

### Scan Entire Drive Excluding Small Files

```bash
java -jar duplicate-finder-cli.jar \
  --min-size 1048576 \
  -t 8 \
  -v \
  /
```

### Export for Data Analysis

```bash
java -jar duplicate-finder-cli.jar \
  -f json \
  -o duplicates.json \
  /path/to/scan
```

## Development

### Running Tests

```bash
mvn test
```

### Building from Source

```bash
git clone <repository-url>
cd duplicate-finder
mvn clean package
```

### Project Structure

- **src/main/java**: Application source code
- **src/main/resources**: Configuration files
- **src/test/java**: Unit tests
- **target/**: Compiled artifacts

## Performance

Typical performance on modern hardware:
- **Small files** (<1MB): ~1000-2000 files/second
- **Medium files** (1-10MB): ~200-500 files/second
- **Large files** (>10MB): Limited by disk I/O

Performance factors:
- CPU cores (for parallel hashing)
- Disk speed (SSD vs HDD)
- File size distribution
- Number of potential duplicates

## Troubleshooting

### OutOfMemoryError

Increase JVM heap size:
```bash
java -Xmx2g -jar duplicate-finder-cli.jar /path
```

### Slow Performance

- Reduce thread count if disk-limited: `-t 2`
- Increase minimum file size: `--min-size 1048576`
- Exclude unnecessary directories

### Permission Errors

- Run with appropriate permissions
- Use `--include-hidden` carefully on Unix systems

## Limitations

- Symlinks are followed (may cause issues with circular links)
- Very large files (>2GB) may be slow to hash
- Memory usage grows with number of files (approx. 1KB per file)

## License

This project is provided as-is for educational and practical use.

## Contributing

Contributions welcome! Please feel free to submit issues or pull requests.

## Roadmap

Potential future enhancements:
- Incremental scanning (cache previous results)
- File deletion/moving capabilities
- Hard link creation
- Pattern-based exclusions
- Network drive support optimization
- Database storage for large scans
