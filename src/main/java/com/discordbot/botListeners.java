package com.discordbot;

import java.util.ArrayList;

import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.ScheduledEvent;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.events.guild.scheduledevent.ScheduledEventCreateEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;

public class botListeners extends ListenerAdapter
{
    final String sinfoGuildId = "1306826438283886684";
    final String whoAreYouRoleId = "1335359664052764865";
    

    @Override
    public void onGuildMemberJoin(GuildMemberJoinEvent event)
    {
        TextChannel introChannel = event.getJDA().getTextChannelById("1333284697383374848");
        Role whoAreYouRole = event.getGuild().getRoleById(whoAreYouRoleId);
        User user = event.getUser();
        if (event.getGuild().getId().equals(sinfoGuildId))
        {
                event.getGuild()
                     .addRoleToMember(user, whoAreYouRole)
                     .queue();
                user.openPrivateChannel()
                    .flatMap(channel -> channel.sendMessage("Please introduce yourself in the " + introChannel.getAsMention() + " channel in order to remove the \"Who are you?\" role.")).queue();
        }
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event)
    {
        if (event.getAuthor().isBot()) return;
        Message.suppressContentIntentWarning(); //supresses dumb warning
        String msg = event.getMessage().getContentRaw();
        String msgId = event.getMessage().getId();
        User self = event.getJDA().getSelfUser();
        TextChannel introChannel = event.getJDA().getTextChannelById("1333284697383374848");
        if (msg.contains(self.getId()) || msg.toLowerCase().contains("clanker"))
        {
            if (msg.toLowerCase().contains("clanker"))
            {
                event.getChannel()
                     .deleteMessageById(msgId)
                     .queue();
                event.getChannel()
                     .sendMessage(":middle_finger:")
                     .queue();
                return;
            }
            else
            {
                event.getChannel()
                     .sendMessage("Leave me alone nerd")
                     .queue();
                return; 
            }
            
        }
        else if (event.getGuild().getId().equals(sinfoGuildId))
        {
            if (event.getChannel().equals(introChannel))
            {
                Role whoAreYouRole = event.getGuild().getRoleById(whoAreYouRoleId);
                if (event.getGuild().retrieveMember(event.getAuthor()).getJDA().getRoles().contains(whoAreYouRole))
                {
                    event.getGuild()
                         .removeRoleFromMember(event.getAuthor(), whoAreYouRole)
                         .queue();
                }
            }
        }
    }

    @Override
    public void onSlashCommandInteraction(SlashCommandInteractionEvent event)
    {
        if (event.getName().equals("give_role"))
        {   
            event.deferReply().queue();
            OptionMapping userOption = event.getOption("user");
            OptionMapping roleOption = event.getOption("role");
            User user = userOption.getAsUser();
            Role role = roleOption.getAsRole();
            event.getGuild()
                 .addRoleToMember(user, role)
                 .queue();
            event.getHook()
                 .sendMessage(role.getAsMention() + " was given to: "+ user.getAsMention())
                 .queue();

        }
        
        else if (event.getName().equals("remove_role"))
        {
            event.deferReply().queue();
            OptionMapping userOption = event.getOption("user");
            OptionMapping roleOption = event.getOption("role");
            User user = userOption.getAsUser();
            Role role = roleOption.getAsRole();
            event.getGuild().removeRoleFromMember(user, role).queue();
            event.getHook().sendMessage(role.getAsMention() + " was removed from: "+ user.getAsMention()).queue();
        }

        else if (event.getName().equals("readings"))
        {
            OptionMapping weekOption = event.getOption("week");
            Integer week = weekOption.getAsInt();
            switch (week)
            {
                case 1:
                    event.reply("Week 1 readings are:\nThemes for brotherhood: 1-30")
                            .setEphemeral(true)
                            .queue();
                            break;
                case 2:
                    event.reply("Week 2 readings are:\nThemes for brotherhood: 73, 75-77, 79, 80-81, 88\nAdditional Materials Resource: 3-5")
                            .setEphemeral(true)
                            .queue();
                            break;
                case 3:
                    event.reply("Week 3 readings are:\nThemes for brotherhood: 51-52, 60-64, 82-87\nAdditional Materials Resource: 6")
                            .setEphemeral(true)
                            .queue();
                            break;
                case 4:
                    event.reply("Week 4 readings are:\nThemes for brotherhood: 65-69, 73-74, 78, 91-95, 103-104, 124-127, 134-136\nAdditional Materials Resource: 7-8")
                            .setEphemeral(true)
                            .queue();
                            break;
                case 5:
                    event.reply("Week 5 readings are:\nThemes for brotherhood: 129-133\nAdditional Materials Resource: 9-15")
                            .setEphemeral(true)
                            .queue();
                            break;
                case 6:
                    event.reply("Week 6 readings are:\nThemes for brotherhood: 100-102\nAdditional Materials Resource: 10-15")
                            .setEphemeral(true)
                            .queue();
                            break;
                case 7:
                    event.reply("Week 7 readings are:\nThemes for brotherhood: 105-123")
                            .setEphemeral(true)
                            .queue();
                            break;
                case 8:
                    event.reply("Week 8 readings are:\nThemes for brotherhood: 128, 49-50, 55-58")
                            .setEphemeral(true)
                            .queue();
                            break;
                default:
                    event.reply("A valid week was not entered.")
                            .setEphemeral(true)
                            .queue();
                            break;
            }

        }
    }
}
