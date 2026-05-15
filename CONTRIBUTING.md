# Contributing to Kabaddi Arena

Thank you for considering contributing to Kabaddi Arena! This document provides guidelines for contributing to the project.

## Code of Conduct

- Be respectful and inclusive
- Welcome newcomers and help them learn
- Focus on constructive feedback
- Respect differing viewpoints and experiences

## How to Contribute

### Reporting Bugs

1. Check if the bug has already been reported in Issues
2. If not, create a new issue with:
   - Clear title and description
   - Steps to reproduce
   - Expected vs actual behavior
   - Screenshots if applicable
   - Device and Android version

### Suggesting Features

1. Check if the feature has been suggested
2. Create a new issue with:
   - Clear description of the feature
   - Why it would be useful
   - Possible implementation approach

### Pull Requests

1. **Fork the repository**
2. **Create a feature branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

3. **Make your changes**
   - Follow the existing code style
   - Add comments for complex logic
   - Update documentation if needed

4. **Test your changes**
   - Run the app and test thoroughly
   - Ensure no existing features are broken

5. **Commit your changes**
   ```bash
   git commit -m "Add: brief description of changes"
   ```
   
   Commit message format:
   - `Add:` for new features
   - `Fix:` for bug fixes
   - `Update:` for improvements
   - `Refactor:` for code refactoring
   - `Docs:` for documentation changes

6. **Push to your fork**
   ```bash
   git push origin feature/your-feature-name
   ```

7. **Create a Pull Request**
   - Provide clear description of changes
   - Reference any related issues
   - Add screenshots for UI changes

## Development Setup

### Prerequisites
- Android Studio Arctic Fox or later
- JDK 21
- Android SDK 34
- Gradle 8.5+

### Setup Steps
1. Clone your fork
2. Open in Android Studio
3. Sync Gradle
4. Run on emulator or device

## Code Style

### Kotlin
- Follow official Kotlin coding conventions
- Use meaningful variable names
- Add KDoc comments for public functions
- Keep functions small and focused

### XML
- Use meaningful IDs
- Follow Material Design guidelines
- Keep layouts organized and readable

### Architecture
- Follow MVVM pattern
- Keep ViewModels free of Android dependencies
- Use Repository pattern for data access
- Use Coroutines for async operations

## Testing

- Write unit tests for business logic
- Test on multiple Android versions
- Test on different screen sizes
- Verify offline functionality

## Documentation

- Update README.md for new features
- Add inline comments for complex code
- Create separate .md files for major features
- Keep documentation up to date

## Questions?

Feel free to open an issue for any questions or clarifications.

Thank you for contributing! 🙏
