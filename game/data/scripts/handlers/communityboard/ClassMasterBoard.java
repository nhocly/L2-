package handlers.communityboard;

import java.util.List;

import org.l2jmobius.gameserver.CommunityBoardConfig.custom.CommunityBoardConfig;
import org.l2jmobius.gameserver.data.xml.ClassListData;
import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.handler.CommunityBoardHandler;
import org.l2jmobius.gameserver.handler.IParseBoardHandler;
import org.l2jmobius.gameserver.model.actor.Player;
import org.l2jmobius.gameserver.model.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.model.item.ItemTemplate;
import org.l2jmobius.gameserver.model.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillLaunched;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;

/**
 * @author Debug
 */

public class ClassMasterBoard implements IParseBoardHandler {
    private static final String[] COMMANDS = { "_bbsclassmaster", "_bbsclassmaster;change_class" };

    @Override
    public String[] getCommunityBoardCommands() {
        return COMMANDS;
    }

    private int getMinLevelForClassChange(int classLevel) {
        switch (classLevel) {
            case 0: return 20;
            case 1: return 40;
            case 2: return 76;
            default: return Integer.MAX_VALUE;
        }
    }

    @Override
    public boolean parseCommunityBoardCommand(String command, Player player) {
        if (command.equals("_bbsclassmaster")) {
            String html = getClassManagerMenu(player);
            CommunityBoardHandler.separateAndSend(html, player);
            return true;
        } else if (command.startsWith("_bbsclassmaster;change_class")) {
            String[] params = command.split(";");
            if (params.length > 3) {
                int classId = Integer.parseInt(params[2]);
                int itemId = Integer.parseInt(params[3]);

                PlayerClass currentClass = PlayerClass.getPlayerClass(player.getPlayerClass().getId());
                PlayerClass targetClass = PlayerClass.getPlayerClass(classId);

                if (player.getClassIndex() != 0) {
                    player.sendMessage("╨í╨╝╨╡╨╜╨░ ╨║╨╗╨░╤ü╤ü╨░ ╨┤╨╛╤ü╤é╤â╨┐╨╜╨░ ╤é╨╛╨╗╤î╨║╨╛ ╨┤╨╗╤Å ╨╛╤ü╨╜╨╛╨▓╨╜╨╛╨╣ ╨┐╤Ç╨╛╤ä╨╡╤ü╤ü╨╕╨╕.");
                    return true;
                }

                if (!currentClass.getNextClasses().contains(targetClass)) {
                    player.sendMessage("╨Æ╤ï╨▒╤Ç╨░╨╜╨╜╤ï╨╣ ╨║╨╗╨░╤ü╤ü ╨╜╨╡╨┤╨╛╨┐╤â╤ü╤é╨╕╨╝.");
                    return true;
                }

                boolean paid = false;
                List<CommunityBoardConfig.ItemPrice> prices = CommunityBoardConfig.CLASS_MASTER_PRICES.get(currentClass.level());
                if (prices != null && !prices.isEmpty()) {
                    for (CommunityBoardConfig.ItemPrice price : prices) {
                        if (price.itemId == itemId) {
                            if (player.getInventory().getInventoryItemCount(price.itemId, -1) >= price.amount) {
                                player.getInventory().destroyItemByItemId(ItemProcessType.BUY, price.itemId, price.amount, player, null);
                                ItemTemplate item = ItemData.getInstance().getTemplate(price.itemId);
                                String itemName = (item != null) ? item.getName() : ("ID: " + price.itemId);
                                player.sendMessage("╨í╨╝╨╡╨╜╨░ ╨┐╤Ç╨╛╤ä╨╡╤ü╤ü╨╕╨╕ ╨╛╨┐╨╗╨░╤ç╨╡╨╜╨░: " + price.amount + " " + itemName);
                                paid = true;
                            } else {
                                player.sendMessage("╨¥╨╡╨┤╨╛╤ü╤é╨░╤é╨╛╤ç╨╜╨╛ ╨┐╤Ç╨╡╨┤╨╝╨╡╤é╨╛╨▓ ╨┤╨╗╤Å ╨╛╨┐╨╗╨░╤é╤ï ╨▓╤ï╨▒╤Ç╨░╨╜╨╜╨╛╨╣ ╨▓╨░╨╗╤Ä╤é╨╛╨╣.");
                            }
                            break;
                        }
                    }

                    if (!paid) {
                        return true;
                    }
                }

                player.setBaseClass(classId);
                player.setClassTemplate(classId);
                player.broadcastUserInfo();
                player.sendMessage("╨Ü╨╗╨░╤ü╤ü ╨╕╨╖╨╝╨╡╨╜╤æ╨╜ ╨╜╨░: " + ClassListData.getInstance().getClass(player.getPlayerClass()).getClassName());

                player.sendPacket(SystemMessageId.CONGRATULATIONS_YOU_VE_COMPLETED_A_CLASS_TRANSFER);
                player.broadcastPacket(new MagicSkillUse(player, 5103, 1, 0, 0));
                player.broadcastPacket(new MagicSkillLaunched(player, 5103, 1));
                player.broadcastSocialAction(3);

                if (targetClass.getNextClasses().isEmpty()) {
                    player.sendMessage("╨æ╨╛╨╗╤î╤ê╨╡ ╨╜╨╡╤é ╨┤╨╛╤ü╤é╤â╨┐╨╜╤ï╤à ╨┐╤Ç╨╛╤ä╨╡╤ü╤ü╨╕╨╣.");
                }

                String html = getClassManagerMenu(player);
                CommunityBoardHandler.separateAndSend(html, player);
            }
            return true;
        }
        return false;
    }

    public String getClassManagerMenu(Player player) {
        StringBuilder htm = new StringBuilder();
        PlayerClass currentClass = PlayerClass.getPlayerClass(player.getPlayerClass().getId());

        htm.append("<html noscrollbar><body><center><br><br>");
        htm.append("<font name=\"hs12\" color=\"CDB67F\">╨Ü╨╗╨░╤ü╤ü ╨£╨░╤ü╤é╨╡╤Ç</font><br><br>");

        if (!CommunityBoardConfig.CLASS_MASTER_BOARD) {
            htm.append("<font color=\"FF5555\">╨Ü╨╗╨░╤ü╤ü ╨╝╨░╤ü╤é╨╡╤Ç ╨╛╤é╨║╨╗╤Ä╤ç╨╡╨╜!</font>");
        } else {
            int playerLevel = player.getLevel();
            int minLevel = getMinLevelForClassChange(currentClass.level());

            if (currentClass.getNextClasses().isEmpty()) {
                htm.append("<font color=\"AAAAAA\">╨Æ╤ï ╤â╨╢╨╡ ╨┤╨╛╤ü╤é╨╕╨│╨╗╨╕ ╨╝╨░╨║╤ü╨╕╨╝╨░╨╗╤î╨╜╨╛╨╣ ╨┐╤Ç╨╛╤ä╨╡╤ü╤ü╨╕╨╕.</font>");
            } else if (playerLevel >= minLevel) {
                List<CommunityBoardConfig.ItemPrice> prices = CommunityBoardConfig.CLASS_MASTER_PRICES.get(currentClass.level());

                if (prices != null && !prices.isEmpty()) {
                    for (PlayerClass nextClass : currentClass.getNextClasses()) {
                        for (CommunityBoardConfig.ItemPrice price : prices) {
                            ItemTemplate item = ItemData.getInstance().getTemplate(price.itemId);
                            String itemName = (item != null) ? item.getName() : "ID: " + price.itemId;
                            String icon = (item != null && item.getIcon() != null) ? item.getIcon() : "icon.etc_question_mark_i00";

                            htm.append(String.format(
                                    "<table><tr><td><img src=\"%s\" width=32 height=32></td>" +
                                            "<td><button value=\"%s ╨╖╨░ %d %s\" action=\"bypass -h _bbsclassmaster;change_class;%d;%d\" width=200 height=32 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\"></td></tr></table><br>",
                                    icon, nextClass.name(), price.amount, itemName, nextClass.getId(), price.itemId
                            ));
                        }
                    }
                }
            } else {
                htm.append("<font color=\"AAAAAA\">╨ƒ╨╛╨▓╤ï╤ü╤î╤é╨╡ ╤â╤Ç╨╛╨▓╨╡╨╜╤î ╨┤╨╛ <font color=\"CDB67F\">")
                        .append(minLevel)
                        .append("</font>, ╤ç╤é╨╛╨▒╤ï ╤ü╨╝╨╡╨╜╨╕╤é╤î ╨║╨╗╨░╤ü╤ü.</font>");
            }
        }

        htm.append("<br><button value=\"╨¥╨░╨╖╨░╨┤\" action=\"bypass -h _bbshome\" width=150 height=30 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\" />");
        htm.append("</center></body></html>");
        return htm.toString();
    }
}
