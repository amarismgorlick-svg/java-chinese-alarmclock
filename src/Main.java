import java.util.Scanner;
import javax.sound.sampled.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.File;
import java.io.InputStream;
import java.time.*;

/**
* This program creates a command line alarm clock for a chinese class. 
*
* @author Amaris Gorlick
* @version 1.0
* @since 2026-11-30
*/

public class Main {
    public static void main(String[] args) {
        //Use to check if the alarm has rung today because typing stop will still ring again until the minute is up because I only compared minutes.
        LocalDate dayLastRung = null;
        Scanner sc = new Scanner(System.in);
        //txt file is used because only a singular alarm for user is saved to ring again at same time next day
        Path saveAlarm = Path.of("alarm.txt");
        while (true) {
            //Use regex to be able to restrict user input and create cleaner conversions to LocalTime rather than a buch of ifs and trys to check input
            String regex = "^(1[0-2]|[1-9]):[0-5][0-9] [ap]m$";
            String classTime = "";
            //checks to see if there is already a saved alarm so that it can be reused
            if (Files.exists(saveAlarm)) {
                try {
                    classTime = Files.readString(saveAlarm);
                } catch (Exception e){

                }
                System.out.println("Alarm will ring at " + classTime);
            } else {
                System.out.println("When do you need to wake up for Chinese class? ");
                classTime = sc.nextLine().trim();
                //loops until the user matches the input restrictions so the conversions later are easy
                while (!classTime.matches(regex)) {
                    System.out.println("Please enter your time in this format, ##:## am/pm");
                    classTime = sc.nextLine().trim();
                }
                try {
                    Files.writeString(saveAlarm, classTime);
                } catch (Exception e) {

                }
            }

            //Used an array to split up the user input to use the number and text part of the alarm to create correct time
            String[] alarmTime = classTime.trim().split(":");
            String alarmHour = alarmTime[0];
            String alarmMinute = alarmTime[1].substring(0,2);
            String timeDay = alarmTime[1].substring(3);
            int hour = Integer.parseInt(alarmHour);
            int min = Integer.parseInt(alarmMinute);
            //Use timeDay to change the hour to a corresponding 24 hour clock time to be able to compare to current real time. Check for edge cases
            if (timeDay.equals("pm") && hour != 12) {
            hour += 12;
            } else if (timeDay.equals("am") && hour == 12) {
                hour = 0;
            }
            LocalTime alarm = LocalTime.of(hour, min);
            System.out.println("Alarm set for " + classTime);
            //Checks until the current time is the same as the alarm with only hour and minutes in mind so that the user doesnt have to enter seconds ect
            while (true) { 
                LocalTime irl = LocalTime.now().withSecond(0).withNano(0);
                LocalDate today = LocalDate.now();
                //Previously I implemented sleep for a minute after the stop input so the alarm wouldn't ring again that minute but then the output also waits a minute
                //Here I compared two localdates to avoid using the sleep
                if (irl.equals(alarm) && (dayLastRung == null || !(dayLastRung.equals(today)))) {
                    break;
                }
            }
            LocalTime alarmEndTime = null;
            LocalTime alarmStartTime = null;
            dayLastRung = LocalDate.now();
            // Play alarm sound once the times are the same
            try {
                //wav file is saved into memory so when alarm time is correct the sound can loop.
                InputStream noise = Main.class.getResourceAsStream("ringer.wav");
                AudioInputStream aIS = AudioSystem.getAudioInputStream(noise);
                Clip clip = AudioSystem.getClip();
                clip.open(aIS);
                clip.loop(Clip.LOOP_CONTINUOUSLY);
                //starts count for how long the user takes to stop alarm
                alarmStartTime = LocalTime.now();
                String awake = "";
                //keeps alarm ringing until the user inputs correctly
                while (true) {
                    System.out.println("Type stop to end alarm");
                    awake = sc.nextLine();
                    awake = awake.trim().toLowerCase();
                    if (awake.equals("stop")) { 
                        clip.stop();
                        clip.close();
                        alarmEndTime = LocalTime.now();
                        break;
                    } 
                }
            } catch (Exception e) {
            
            }
            //used Duration rather than having to parse numbers from LocalTime or more complicated methods
            Duration overSleep = Duration.between(alarmStartTime, alarmEndTime);
            double overSleepMinutes = overSleep.toMinutes();
            System.out.println(overSleepMinutes);
            //checking minute difference rather than secods because waking up 2 seconds late won't make you late
            if (overSleepMinutes >= 120) {
                System.out.println("Okay wow. You slept through two whole classes. WAKE UP");
                System.out.println("You must now finish do 3 Chinese workbook pages, an extra credit assignment, and review characters for an hour");
            } else if(overSleepMinutes >= 60) {
                System.out.println("Wow. You completely missed class and Ye Laoshi is very displeased.");
                System.out.println("You must now complete do 3 Chinese workbook pages and an extra credit assignment");
            } else if (overSleepMinutes >= 30) {
                System.out.println("You woke up " + overSleepMinutes + " minutes late. You will probably miss class and Ye Laoshi will not be happy.");
                System.out.println("You must now do 3 Chinese workbook pages");
            }else if (overSleepMinutes >= 10) {
                System.out.println("Your alarm started " + overSleepMinutes + " minutes ago.");
                System.out.println("Hurry up and get ready, you might be a little late.");
            } else {
                System.out.println("Congrats, you woke up on time! Ye Laoshi will be pleased.");
            }
        }
    }
}
