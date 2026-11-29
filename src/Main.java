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
        //load wav file into memory for later
        InputStream noise = Main.class.getResourceAsStream("ringer.wav");
        //Use regex to be able to restrict user input and create cleaner conversions to LocalTime
        String regex = "^(1[0-2]|[1-9]):[0-5][0-9] [ap]m$";
        Scanner sc = new Scanner(System.in);
        System.out.println("What time of the day is your Chinese class at? ");
        String classTime = sc.nextLine().trim();
        //Asks until the user gives valid input
        while (!classTime.matches(regex)) {
           System.out.println("Please enter your time in this format, ##:## am/pm");
            classTime = sc.nextLine().trim();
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
        //Check until the current time is the same as the alarm with only hour and minutes in mind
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
        // Play alarm sound once the times are the same
        try (AudioInputStream aIS = AudioSystem.getAudioInputStream(noise)) {
            Clip clip = AudioSystem.getClip();
            clip.open(aIS);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            LocalTime start = LocalTime.now();
            String awake = "";
            while (true) {
                System.out.println("Type stop to end alarm");
                awake = sc.nextLine();
                awake = awake.trim().toLowerCase();
                if (awake.equals("stop")) { 
                    clip.stop();
                    clip.close();
                    sc.close();
                    LocalTime end = LocalTime.now();
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            sc.close();
        }
    }
}
