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
* @since 2026-11-28
*/

public class Main {
    public static void main(String[] args) {
        while (true) {
        //use txt file rather tha csv because only one thing is saved
        Path saveAlarm = Path.of("alarm.txt");
        //load wav file into memory for later on line 61 for alarm sound
        InputStream noise = Main.class.getResourceAsStream("ringer.wav");
        //Use regex to be able to restrict user input and create cleaner conversions to LocalTime rather than a buch of ifs and trys to check input
        String regex = "^(1[0-2]|[1-9]):[0-5][0-9] [ap]m$";
        String classTime = "";
        Scanner sc = new Scanner(System.in);
        if (Files.exists(saveAlarm)) {
            try {
                classTime = Files.readString(saveAlarm);
            } catch (Exception e){

            }
            System.out.println("Alarm will ring at " + classTime);
        } else {
            System.out.println("When do you need to wake up for Chinese class? ");
            classTime = sc.nextLine().trim();
            //Asks until the user gives valid input
            while (!classTime.matches(regex)) {
                System.out.println("Please enter your time in this format, ##:## am/pm");
                classTime = sc.nextLine().trim();
            }
            try {
                Files.writeString(saveAlarm, classTime);
            } catch (Exception e) {

            }
        }

        //Using an array to split up the user input to create requested alarm time
            String[] alarmTime = classTime.trim().split(":");
            String alarmHour = alarmTime[0];
            String alarmMinute = alarmTime[1].substring(0,2);
            String timeDay = alarmTime[1].substring(3);
            int hour = Integer.parseInt(alarmHour);
            int min = Integer.parseInt(alarmMinute);
        //Use timeDay to change the hour to a corresponding 24 hour clock time. Check for edge cases
        if (timeDay.equals("pm") && hour != 12) {
            hour += 12;
        } else if (timeDay.equals("am") && hour == 12) {
            hour = 0;
        }
        LocalTime alarm = LocalTime.of(hour, min);
        System.out.println("Alarm set for " + alarm + " " + timeDay);
        //Check until the current time is the same as the alarm with only hour and minutes in mind because
        while (true) { 
            try {
                Thread.sleep(500);
            } catch (Exception e) {

            }
            LocalTime irl = LocalTime.now().withSecond(0).withNano(0);
            if (irl.equals(alarm)) {
                break;
            }
        }
        LocalTime alarmEndTime = null;
        LocalTime alarmStartTime = null;
        // Play alarm sound once the times are the same
        try (AudioInputStream aIS = AudioSystem.getAudioInputStream(noise)) {
            Clip clip = AudioSystem.getClip();
            clip.open(aIS);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            alarmStartTime = LocalTime.now();
            String awake = "";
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
            e.printStackTrace();
            
        }
        //stops alarm from reocurring same time on same day after stop
        try {
                Thread.sleep(100000);
            } catch (Exception e) {

            }
        //used Duration rather than having to parse numbers from LocalTime or more complicated methods
        Duration overSleep = Duration.between(alarmStartTime, alarmEndTime);
        double overSleepMinutes = overSleep.toMinutes();
        System.out.println(overSleepMinutes);
        //checking minute difference rather than secods because waking up 2 seconds late won't make you late
        if (overSleepMinutes >= 30) {
            System.out.println("You woke up " + overSleepMinutes + " minutes late. You missed class and Ye Laoshi will not be happy.");
            System.out.println("You must now write do 3 Chinese workbook pages");
        } else if (overSleepMinutes >= 10) {
            System.out.println("Your alarm started " + overSleepMinutes + " minutes ago.");
            System.out.println("Hurry up and get ready, you might be a little late.");
        } else {
            System.out.println("Congrats, you woke up on time! Ye Laoshi will be pleased.");
        }
        }
    }
}
