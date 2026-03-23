package handlers.communityboard;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.l2jmobius.gameserver.CommunityBoardConfig.custom.CommunityBoardConfig;
import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.data.xml.ClassListData;
import org.l2jmobius.gameserver.handler.IParseBoardHandler;
import org.l2jmobius.gameserver.handler.CommunityBoardHandler;
import org.l2jmobius.gameserver.model.actor.Player;
import org.l2jmobius.gameserver.model.actor.holders.player.ClassInfoHolder;

/**
 * @author Debug
 */

public class TopBoard implements IParseBoardHandler
{
    private static final String LOAD_PVP = "SELECT c.char_name, c.pvpkills, c.classid, cl.clan_name " + "FROM characters c LEFT JOIN clan_data cl ON c.clanid = cl.clan_id " + "WHERE c.accesslevel=0 ORDER BY c.pvpkills DESC LIMIT 25";
    private static final String LOAD_PK = "SELECT c.char_name, c.pkkills, c.classid, cl.clan_name " + "FROM characters c LEFT JOIN clan_data cl ON c.clanid = cl.clan_id " + "WHERE c.accesslevel=0 ORDER BY c.pkkills DESC LIMIT 25";
    private static final String LOAD_FAME = "SELECT c.char_name, c.fame, c.classid, cl.clan_name " + "FROM characters c LEFT JOIN clan_data cl ON c.clanid = cl.clan_id " + "WHERE c.accesslevel=0 ORDER BY c.fame DESC LIMIT 25";
    private static final String LOAD_ONLINE = "SELECT c.char_name, c.online, c.classid, cl.clan_name " + "FROM characters c LEFT JOIN clan_data cl ON c.clanid = cl.clan_id " + "WHERE c.accesslevel=0 ORDER BY c.online DESC LIMIT 25";
    private static final String LOAD_ADENA = "SELECT c.char_name, SUM(i.count) AS adena, c.classid, cl.clan_name " + "FROM characters c " + "JOIN items i ON c.charId = i.owner_id " + "LEFT JOIN clan_data cl ON c.clanid = cl.clan_id " + "WHERE c.accesslevel = 0 AND i.item_id = 57 " + "GROUP BY c.char_name, c.classid, cl.clan_name " + "ORDER BY adena DESC " + "LIMIT 25";
    private static final String LOAD_CLANS = "SELECT clan_name, clan_level, ally_name, reputation_score " + "FROM clan_data ORDER BY clan_level DESC, reputation_score DESC LIMIT 25";

    private static final String[] COMMANDS = {
            "_bbstopboard",
            "_bbstopboard;pvp",
            "_bbstopboard;pk",
            "_bbstopboard;fame",
            "_bbstopboard;online",
            "_bbstopboard;adena",
            "_bbstopboard;clan"
    };

    @Override
    public String[] getCommunityBoardCommands()
    {
        return COMMANDS;
    }

    @Override
    public boolean parseCommunityBoardCommand(String command, Player player)
    {

        if (!CommunityBoardConfig.ENABLE_TOP_BOARD)
        {
            CommunityBoardHandler.separateAndSend("<html><body><center><br><br><font color=FF0000>╨ó╨╛╨┐ ╨╛╤é╨║╨╗╤Ä╤ç╤æ╨╜ ╨░╨┤╨╝╨╕╨╜╨╕╤ü╤é╤Ç╨░╤é╨╛╤Ç╨╛╨╝.</font></center></body></html>", player);
            return false;
        }

        String type = "pvp";
        if (command.contains(";"))
        {
            type = command.split(";")[1];
        }

        String html = buildTopHtml(type);
        CommunityBoardHandler.separateAndSend(html, player);
        return true;
    }

    private String buildTopHtml(String type)
    {
        String title;
        String column;
        String columnTitle;
        String query;
        boolean isAdena = false;

        switch (type)
        {
            case "pk":
                title = "Top 25 PK";
                column = "pkkills";
                columnTitle = "Kills";
                query = LOAD_PK;
                break;
            case "fame":
                title = "Top 25 Fame";
                column = "Fame";
                columnTitle = "Fame";
                query = LOAD_FAME;
                break;
            case "online":
                title = "Top 25 Online";
                column = "Online";
                columnTitle = "Status";
                query = LOAD_ONLINE;
                break;
            case "adena":
                title = "Top 25 Riche";
                column = "adena";
                columnTitle = "Adena";
                query = LOAD_ADENA;
                isAdena = true;
                break;
            case "clan":
                title = "Top 25 Clans";
                column = "clan_level";
                columnTitle = "╨ú╤Ç╨╛╨▓╨╡╨╜╤î";
                query = LOAD_CLANS;
                break;
            default:
                title = "Top 25 PvP";
                column = "pvpkills";
                columnTitle = "Kills";
                query = LOAD_PVP;
                break;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("<html><body><center>");
        sb.append("<br><br><font name=\"hs12\" color=\"LEVEL\">").append(title).append("</font><br><br>");
        sb.append("<table width=320><tr>");
        sb.append("<td><button value=\"PvP\" action=\"bypass _bbstopboard;pvp\" width=60 height=20 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\"></td>");
        sb.append("<td><button value=\"PK\" action=\"bypass _bbstopboard;pk\" width=60 height=20 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\"></td>");
        sb.append("<td><button value=\"Fame\" action=\"bypass _bbstopboard;fame\" width=60 height=20 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\"></td>");
        sb.append("<td><button value=\"Online\" action=\"bypass _bbstopboard;online\" width=60 height=20 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\"></td>");
        sb.append("<td><button value=\"Adena\" action=\"bypass _bbstopboard;adena\" width=60 height=20 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\"></td>");
        sb.append("<td><button value=\"Clans\" action=\"bypass _bbstopboard;clan\" width=60 height=20 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\"></td>");
        sb.append("</tr></table><br>");
        sb.append("<table width=700 border=1 cellspacing=0 cellpadding=4 bgcolor=111111>");
        sb.append("<tr>");
        sb.append("<td width=40 align=center><font color=LEVEL>Γäû</font></td>");

        if ("clan".equals(type))
        {
            sb.append("<td width=200 align=center><font color=LEVEL>╨¥╨░╨╖╨▓╨░╨╜╨╕╨╡ ╨Ü╨╗╨░╨╜╨░</font></td>");
            sb.append("<td width=80 align=center><font color=LEVEL>╨ú╤Ç╨╛╨▓╨╡╨╜╤î</font></td>");
            sb.append("<td width=180 align=center><font color=LEVEL>╨É╨╗╤î╤Å╨╜╤ü</font></td>");
            sb.append("<td width=130 align=center><font color=LEVEL>╨á╨╡╨┐╤â╤é╨░╤å╨╕╤Å</font></td>");
        }
        else
        {
            sb.append("<td width=160 align=center><font color=LEVEL>╨ÿ╨╝╤Å</font></td>");
            sb.append("<td width=130 align=center><font color=LEVEL>").append(columnTitle).append("</font></td>");
            sb.append("<td width=180 align=center><font color=LEVEL>╨Ü╨╗╨░╨╜</font></td>");
            sb.append("<td width=180 align=center><font color=LEVEL>╨ƒ╤Ç╨╛╤ä╨╡╤ü╤ü╨╕╤Å</font></td>");
        }

        sb.append("</tr>");

        try (Connection con = DatabaseFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery())
        {
            int rank = 1;
            if ("clan".equals(type))
            {
                while (rs.next())
                {
                    String clanName = rs.getString("clan_name");
                    int clanLevel = rs.getInt("clan_level");
                    String allyName = rs.getString("ally_name");
                    int reputation = rs.getInt("reputation_score");

                    if (allyName == null || allyName.isEmpty())
                    {
                        allyName = "-";
                    }

                    sb.append("<tr>");
                    sb.append("<td align=center>").append(rank).append("</td>");
                    sb.append("<td align=center>").append(clanName).append("</td>");
                    sb.append("<td align=center>").append(clanLevel).append("</td>");
                    sb.append("<td align=center>").append(allyName).append("</td>");
                    sb.append("<td align=center>").append(reputation).append("</td>");
                    sb.append("</tr>");
                    rank++;
                }
            }
            else
            {
                while (rs.next())
                {
                    String name = rs.getString("char_name");
                    String value;
                    if ("online".equals(type))
                    {
                        int status = rs.getInt(column);
                        value = status == 1 ? "<font color=\"00FF00\">Online</font>" : "<font color=\"FF0000\">Offline</font>";
                    }
                    else if (isAdena)
                    {
                        long adenaAmount = rs.getLong(column);
                        value = String.format("%,d", adenaAmount);
                    }
                    else
                    {
                        value = String.valueOf(rs.getInt(column));
                    }

                    String clan = rs.getString("clan_name");
                    if (clan == null || clan.isEmpty())
                    {
                        clan = "-";
                    }

                    int classId = rs.getInt("classid");
                    ClassInfoHolder classInfo = ClassListData.getInstance().getClass(classId);
                    String className = (classInfo != null) ? classInfo.getClassName() : "╨¥╨╡╨╕╨╖╨▓╨╡╤ü╤é╨╜╨╛";

                    sb.append("<tr>");
                    sb.append("<td align=center>").append(rank).append("</td>");
                    sb.append("<td align=center>").append(name).append("</td>");
                    sb.append("<td align=center>").append(value).append("</td>");
                    sb.append("<td align=center>").append(clan).append("</td>");
                    sb.append("<td align=center>").append(className).append("</td>");
                    sb.append("</tr>");
                    rank++;
                }
            }
        }
        catch (Exception e)
        {
            sb.append("<tr><td colspan=5>╨₧╤ê╨╕╨▒╨║╨░ ╨╖╨░╨│╤Ç╤â╨╖╨║╨╕ ╨┤╨░╨╜╨╜╤ï╤à.</td></tr>");
            e.printStackTrace();
        }

        sb.append("</table>");
        sb.append("<br><button value=\"╨¥╨░╨╖╨░╨┤\" action=\"bypass _bbshome\" width=80 height=25 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\">");
        sb.append("</center></body></html>");
        return sb.toString();
    }
}
