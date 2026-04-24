# Quiz Leaderboard System

## Overview
This project collects quiz scores from an API, removes duplicate entries, and generates a leaderboard.

## Objective
- Poll API 10 times
- Remove duplicate data
- Calculate total score per participant
- Generate leaderboard
- Compute total score of all users
- Submit result to API

## Technologies Used
- Java
- HTTPURLConnection
- JSON

## Workflow
1. Call API 10 times
2. Wait 5 seconds between calls
3. Remove duplicates using (roundId + participant)
4. Aggregate scores
5. Sort leaderboard
6. Calculate total score
7. Submit via POST API

## Sample Output
[
 {"participant":"Alice","totalScore":100},
 {"participant":"Bob","totalScore":120}
]

Total Score (All Users): 220
