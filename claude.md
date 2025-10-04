# Leitner App - Android Flashcard Application

## Overview
A Leitner system flashcard application built with java. The app implements the spaced repetition algorithm to help users learn vocabulary efficiently.

## Core Features

### Leitner System Implementation
- **5 visible levels** for words progression (levels 1-5)
- **Level 6**: Words are considered learned and are hidden from active study
- **Level progression**: Words advance through levels based on correct answers
- **Spaced repetition**: Review intervals increase with each level

### Word Management
- **Adding words**: New words start at level 1 and scheduled for +1 day (tomorrow)
- **Review scheduling**: Each level has specific review intervals
- **Progress tracking**: Visual indicators of learning progress

### User Interface
- **Clean and intuitive navigation**
- **Responsive layout for different screen sizes**
- UI supports persian/english/german/french/spanish/turkish. persian is default language
- on settings page, user can change the UI language


## Technical Architecture

### Project Structure

### Key Components

#### UI Layer
- **MainActivity**: Entry point with navigation setup
- **Screens**: Add Word, Review Words, Statistics, Settings

#### Business Logic
- **Leitner Algorithm**: Implements spaced repetition scheduling
- **Level Manager**: Handles word progression between levels
- **Review Scheduler**: Manages when words should appear for review

## Level System Details

### Level Progression Rules
1. **Level 1**: New words, review after 1 day
2. **Level 2**: Review after 2 days
3. **Level 3**: Review after 4 days
4. **Level 4**: Review after 8 days
5. **Level 5**: Review after 16 days
6. **Level 6**: Words mastered (hidden from active review)

### Review Mechanics
- **Correct answer**: Word moves to next level
- **Incorrect answer**: Word returns to level 1
- **Skip option**: Keep word at current level
- **Daily limit**: Configurable number of words per day

## Development Guidelines

use as native components as you can for UI and other stuff

### Database Schema
```kotlin
@Entity(tableName = "words")
data class Word(
    @PrimaryKey val id: String,
    val word: String,
    val translation: String,
    val level: Int = 1,
    val nextReviewDate: Long,
    val addedDate: Long,
    val example: String,
)
```

### Features to Implement
1. **Word library**: store verbs/adjectives/adverbs/nouns in english, german,spanish, french, turkish in .json files so user can use them. when the user clicks on word library, first it asks for the target language, then it shows all the words in that language so user can pick some of them. each word should have word-translation-examples. each json file contains one language
2. **Audio Pronunciation**: Text-to-speech integration for word
3. **Statistics Dashboard**: Learning progress visualization
4. **Widget**: Daily review reminder
5. **Dark Mode**: Theme switching support

## Testing Strategy
no tests
