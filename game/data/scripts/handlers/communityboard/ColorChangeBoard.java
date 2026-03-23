package handlers.communityboard;

import java.sql.Connection;
import java.sql.PreparedStatement;

import org.l2jmobius.gameserver.CommunityBoardConfig.custom.CommunityBoardConfig;
import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.handler.CommunityBoardHandler;
import org.l2jmobius.gameserver.handler.IParseBoardHandler;
import org.l2jmobius.gameserver.model.actor.Player;
import org.l2jmobius.gameserver.model.item.ItemTemplate;
import org.l2jmobius.gameserver.model.item.enums.ItemProcessType;

/**
 * @author Debug
 */

public class ColorChangeBoard implements IParseBoardHandler
{
    private static final String[] COMMANDS = {
            "_bbcolorchange",
            "_bbcolorchange;nick",
            "_bbcolorchange;title"
    };

    private static final String[] COLORS = CommunityBoardConfig.COLOR_CHANGE_COLORS;
    private static final String[] COLOR_NAMES = CommunityBoardConfig.COLOR_CHANGE_COLOR_NAMES;

    private static final int PAYMENT_ITEM_ID = CommunityBoardConfig.COLOR_CHANGE_ITEM_ID;
    private static final long PAYMENT_AMOUNT = CommunityBoardConfig.COLOR_CHANGE_ITEM_AMOUNT;

    @Override
    public String[] getCommunityBoardCommands()
    {
        return COMMANDS;
    }

    @Override
    public boolean parseCommunityBoardCommand(String command, Player player)
    {

        if (!CommunityBoardConfig.COLOR_CHANGE_SERVICE_ENABLED)
        {
            player.sendMessage("╨í╨╡╤Ç╨▓╨╕╤ü ╨╛╤é╨║╨╗╤Ä╤ç╨╡╨╜.");
            return false;
        }

        if (command.equals("_bbcolorchange"))
        {
            CommunityBoardHandler.separateAndSend(getSelectionPage(), player);
            return true;
        }
        else if (command.startsWith("_bbcolorchange;"))
        {
            String[] params = command.split(";");
            if (params.length < 3)
            {
                return false;
            }

            String type = params[1]; // nick ╨╕╨╗╨╕ title
            String colorCode = params[2];

            // ╨¥╨░╨╣╤é╨╕ ╤å╨▓╨╡╤é
            int colorId = -1;
            for (int i = 0; i < COLORS.length; i++)
            {
                if (COLORS[i].equalsIgnoreCase(colorCode))
                {
                    colorId = i;
                    break;
                }
            }
            if (colorId == -1)
            {
                player.sendMessage("╨ª╨▓╨╡╤é ╨╜╨╡ ╨╜╨░╨╣╨┤╨╡╨╜.");
                return true;
            }

            changeColor(player, colorId, type.equals("nick"));
            CommunityBoardHandler.separateAndSend(getSelectionPage(), player);
            return true;
        }
        return false;
    }

    private String getSelectionPage()
    {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body><center><br><br>");
        sb.append("<font name=\"hs12\" color=\"CDB67F\">╨í╨╝╨╡╨╜╨░ ╤å╨▓╨╡╤é╨░ ╨╜╨╕╨║╨░ ╨╕ ╤é╨╕╤é╤â╨╗╨░</font><br><br>");
        sb.append("<scrollbar height=300 width=600>");
        sb.append("<table border=\"0\" cellspacing=\"0\" cellpadding=\"5\" bgcolor=\"2E2E2E\" width=\"600\" style=\"border:1px solid #CDB67F;\">");
        sb.append("<tr>");
        sb.append("<td width=\"30\" align=\"center\"><font color=\"LEVEL\">Γäû</font></td>");
        sb.append("<td width=\"120\" align=\"center\"><font color=\"LEVEL\">╨ª╨▓╨╡╤é</font></td>");
        sb.append("<td width=\"120\" align=\"center\"><font color=\"LEVEL\">╨¥╨╕╨║</font></td>");
        sb.append("<td width=\"120\" align=\"center\"><font color=\"LEVEL\">╨ó╨╕╤é╤â╨╗</font></td>");
        sb.append("</tr>");

        for (int i = 0; i < COLORS.length; i++)
        {
            String color = COLORS[i];
            String name = COLOR_NAMES[i];

            sb.append("<tr>");
            sb.append("<td align=\"center\">").append(i + 1).append("</td>");
            sb.append("<td align=\"center\"><font color=#").append(color).append(">").append(name).append("</font></td>");
            sb.append("<td align=\"center\">");
            sb.append("<button value=\"╨Æ╤ï╨▒╤Ç╨░╤é╤î\" action=\"bypass _bbcolorchange;nick;").append(color).append("\" ");
            sb.append("width=80 height=22 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\" />");
            sb.append("</td>");
            sb.append("<td align=\"center\">");
            sb.append("<button value=\"╨Æ╤ï╨▒╤Ç╨░╤é╤î\" action=\"bypass _bbcolorchange;title;").append(color).append("\" ");
            sb.append("width=80 height=22 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\" />");
            sb.append("</td>");
            sb.append("</tr>");
        }

        sb.append("</table>");
        sb.append("</scrollbar><br>");

        ItemTemplate item = ItemData.getInstance().getTemplate(PAYMENT_ITEM_ID);
        String itemName = (item != null) ? item.getName() : "ID: " + PAYMENT_ITEM_ID;
        String formattedAmount = String.format("%,d", PAYMENT_AMOUNT).replace(',', ' ');
        String icon = (item != null && item.getIcon() != null) ? item.getIcon() : "icon.etc_adena_i00";

        sb.append(String.format(
                "<img src=\"%s\" width=32 height=32> <font color=\"CDB67F\">╨í╤é╨╛╨╕╨╝╨╛╤ü╤é╤î ╨╕╨╖╨╝╨╡╨╜╨╡╨╜╨╕╤Å: %s %s</font><br><br>",
                icon, formattedAmount, itemName
        ));
        sb.append("<button value=\"╨¥╨░╨╖╨░╨┤\" action=\"bypass _bbshome\" width=180 height=30 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\" />");
        sb.append("</center></body></html>");
        return sb.toString();
    }

    private int rgbToBgr(String hexColor)
    {
        int r = Integer.parseInt(hexColor.substring(0, 2), 16);
        int g = Integer.parseInt(hexColor.substring(2, 4), 16);
        int b = Integer.parseInt(hexColor.substring(4, 6), 16);
        return (b << 16) | (g << 8) | r;
    }

    private void changeColor(final Player player, final int colorId, final boolean isName)
    {
        if (colorId < 0 || colorId >= COLORS.length)
        {
            player.sendMessage("╨ª╨▓╨╡╤é ╨╜╨╡ ╨╜╨░╨╣╨┤╨╡╨╜.");
            return;
        }

        if (!player.destroyItemByItemId(ItemProcessType.BUY, PAYMENT_ITEM_ID, PAYMENT_AMOUNT, player, true))
        {
            player.sendMessage("╨¥╨╡╨┤╨╛╤ü╤é╨░╤é╨╛╤ç╨╜╨╛ ╨░╨┤╨╡╨╜╤ï ╨┤╨╗╤Å ╤ü╨╝╨╡╨╜╤ï ╤å╨▓╨╡╤é╨░.");
            return;
        }

        final int colorValue = rgbToBgr(COLORS[colorId]);

        if (isName)
        {
            player.getAppearance().setNameColor(colorValue);
            player.sendMessage("╨Æ╤ï ╤â╤ü╨┐╨╡╤ê╨╜╨╛ ╤ü╨╝╨╡╨╜╨╕╨╗╨╕ ╤å╨▓╨╡╤é ╨╜╨╕╨║╨░.");
            updateColorInDB(player.getObjectId(), colorValue, true);
        }
        else
        {
            player.getAppearance().setTitleColor(colorValue);
            player.sendMessage("╨Æ╤ï ╤â╤ü╨┐╨╡╤ê╨╜╨╛ ╤ü╨╝╨╡╨╜╨╕╨╗╨╕ ╤å╨▓╨╡╤é ╤é╨╕╤é╤â╨╗╨░.");
            updateColorInDB(player.getObjectId(), colorValue, false);
        }

        player.broadcastUserInfo();
    }

    private void updateColorInDB(int objectId, int color, boolean isName)
    {
        String sql = isName
                ? "UPDATE characters SET name_color=? WHERE charId=?"
                : "UPDATE characters SET title_color=? WHERE charId=?";

        try (Connection con = DatabaseFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, color);
            ps.setInt(2, objectId);
            ps.executeUpdate();
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }
}
