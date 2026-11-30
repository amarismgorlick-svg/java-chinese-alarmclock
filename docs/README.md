# java-chinese-alarmclock
Java automated command line alarm clock with repercussions based on how long alarm is ignored.

## The Problem
When I am up late studying I become super tired and forget to set my morning alarm. I often end up oversleeping and I show up late to my Chinese lecture almost everyday. This causes me to miss important information and sets a bad reputation with my professor.

## How It Works
- [x] Alarm rings at needed time
- [x] User can stop alarm
- [x] Records time it takes to stop alarm for repercussions
- [x] Saves alarm for user to ring again the next day
<img width="500" height="500" alt="sequenceDiagram drawio" src="https://github.com/user-attachments/assets/31944730-39f4-42dc-9192-96b7a3a58013" />

## Tech Stack
- java  
- java.time  
- javax.sound.sampled
- java.util.Scanner
- java.nio.File
- text file (alarm.txt)

## Setup
Install: 
- JDK
- Git
```bash
git clone https://github.com/amarismgorlick-svg/java-chinese-alarmclock.git
cd java-chinese-alarmclock
javac src/Main.java
cp ringer.wav src/
```

## Usage
```bash
java -cp src Main
```
Example Of First Run:  
When do you need to wake up for Chinese class?  
10:11 pm  
Alarm set for 22:11 pm  
Type stop to end alarm  
stop  
0.0  
Congrats, you woke up on time! Ye Laoshi will be pleased.

## Roadmap
- [ ] Ability to check if repercussions completed are correct
- [ ] Secondary alarm that goes off later to make sure person is up
- [ ] Snooze feature
- [x] Increasing repercussions

## Demo
https://www.youtube.com/watch?v=KhQNODcOyIE

## Author
Amaris Gorlick, https://github.com/amarismgorlick-svg
