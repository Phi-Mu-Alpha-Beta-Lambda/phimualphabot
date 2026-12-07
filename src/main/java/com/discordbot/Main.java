package com.discordbot;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.entities.ScheduledEvent;
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.requests.GatewayIntent;
import io.github.cdimascio.dotenv.Dotenv;

public class Main 
{
    public static void main(String[] args) throws InterruptedException 
    {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        Dotenv dotenv = Dotenv.load();

        final String sinfoGuildId = "1306826438283886684";
        final String eventsChannelId = "1435404227122958449";
        final String token = dotenv.get("DISCORD_TOKEN");
        
        JDA jda = JDABuilder.createDefault(token)
                .enableIntents(GatewayIntent.MESSAGE_CONTENT)
                .enableIntents(GatewayIntent.GUILD_MEMBERS)
                .setActivity(Activity.listening("Hail Sinfonia"))
                .addEventListeners(new botListeners())
                .build().awaitReady();

        Runnable task = () -> 
        {
            LocalDateTime now = LocalDateTime.now();
            ArrayList<ScheduledEvent> events = pullEventsToList(jda, sinfoGuildId);
            int eventLen = jda.getGuildById(sinfoGuildId).getScheduledEvents().size();
            for (int i = 0; i < eventLen; i++)
            {
                String eventName = events.get(i).getName();
                LocalTime startTime = events.get(i).getStartTime().atZoneSameInstant(ZoneId.systemDefault()).toLocalTime();
                LocalDate startDate = events.get(i).getStartTime().atZoneSameInstant(ZoneId.systemDefault()).toLocalDate();
                if (startTime.equals(now.toLocalTime().withSecond(0).withNano(0)) && now.toLocalDate().equals(startDate.minusDays(1)))
                {
                    jda.getGuildById(sinfoGuildId).getTextChannelById(eventsChannelId).sendMessage("Event: " + eventName + "\nStarting in 24 Hours").queue();
                }
                if (startTime.minusHours(2).equals(now.toLocalTime().withSecond(0).withNano(0)) && now.toLocalDate().equals(startDate))
                {
                    jda.getGuildById(sinfoGuildId).getTextChannelById(eventsChannelId).sendMessage("Event: " + eventName + "\nStarting in 2 Hours").queue();
                }
            }   
            
        };

        // Run the task every minute
        scheduler.scheduleAtFixedRate(task, 0, 1, TimeUnit.MINUTES);

        // System.out.println(jda.getGuildById(sinfoGuildId).getScheduledEventById("1433288079031931002").getStartTime().atZoneSameInstant(ZoneId.systemDefault()).toLocalTime());
        // This is a test
        //commands
        jda.updateCommands().addCommands(
                Commands.slash("readings", "Gives the list of readings for that week.")
                        .addOption(OptionType.INTEGER, "week", "The week of the readings you want", true),
                Commands.slash("give_role", "Gives the role to someone.")
                        .addOption(OptionType.USER, "user", "The user you want to give the role to.", true)
                        .addOption(OptionType.ROLE, "role", "The role you want to give the user.", true)
                        .setDefaultPermissions(DefaultMemberPermissions.DISABLED),
                Commands.slash("remove_role", "Removes the role to someone.")
                        .addOption(OptionType.USER, "user", "The user you want to remove a role from.", true)
                        .addOption(OptionType.ROLE, "role", "The role you want to remove from the user.", true)
                        .setDefaultPermissions(DefaultMemberPermissions.DISABLED)
        ).queue();
    }

    public static ArrayList<ScheduledEvent> pullEventsToList(JDA jda, String guildId)
    {
        ArrayList<ScheduledEvent> events = new ArrayList<ScheduledEvent>();
        int eventsLen = jda.getGuildById(guildId).getScheduledEvents().size();
        for (int i = 0; i < eventsLen; i++)
        {
            events.add(jda.getGuildById(guildId).getScheduledEvents().get(i));
        }
        return events;
    }
}