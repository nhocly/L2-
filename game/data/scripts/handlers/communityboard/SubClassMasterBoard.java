package handlers.communityboard;

import java.sql.Connection;
import java.sql.PreparedStatement;

import org.l2jmobius.gameserver.CommunityBoardConfig.custom.CommunityBoardConfig;
import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.data.xml.ClassListData;
import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.handler.CommunityBoardHandler;
import org.l2jmobius.gameserver.handler.IParseBoardHandler;
import org.l2jmobius.gameserver.model.actor.Player;
import org.l2jmobius.gameserver.model.actor.enums.creature.Race;
import org.l2jmobius.gameserver.model.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.model.actor.holders.player.SubClassHolder;
import org.l2jmobius.gameserver.data.xml.ExperienceData;
import org.l2jmobius.gameserver.model.item.ItemTemplate;
import org.l2jmobius.gameserver.model.item.enums.ItemProcessType;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Debug
 */

public class SubClassMasterBoard implements IParseBoardHandler {
    private static final java.util.logging.Logger LOGGER = java.util.logging.Logger.getLogger(SubClassMasterBoard.class.getName());
    private static final String[] COMMANDS = {
            "_bbssubclassmaster",
            "_bbssubclassmaster;add_subclass",
            "_bbssubclassmaster;change_to_base",
            "_bbssubclassmaster;remove_subclass"
    };

    private static final int BASE_SUBCLASS_LEVEL = 40;
    private static final int MAX_SUBCLASSES = 3;
    private static final int MIN_PLAYER_LEVEL_FOR_SUBCLASS = 75;
    private static final Set<PlayerClass> neverSubclassed = EnumSet.of(PlayerClass.OVERLORD, PlayerClass.WARSMITH);
    private static final Set<PlayerClass> subclasseSet1 = EnumSet.of(PlayerClass.DARK_AVENGER, PlayerClass.PALADIN, PlayerClass.TEMPLE_KNIGHT, PlayerClass.SHILLIEN_KNIGHT);
    private static final Set<PlayerClass> subclasseSet2 = EnumSet.of(PlayerClass.TREASURE_HUNTER, PlayerClass.ABYSS_WALKER, PlayerClass.PLAINS_WALKER);
    private static final Set<PlayerClass> subclasseSet3 = EnumSet.of(PlayerClass.HAWKEYE, PlayerClass.SILVER_RANGER, PlayerClass.PHANTOM_RANGER);
    private static final Set<PlayerClass> subclasseSet4 = EnumSet.of(PlayerClass.WARLOCK, PlayerClass.ELEMENTAL_SUMMONER, PlayerClass.PHANTOM_SUMMONER);
    private static final Set<PlayerClass> subclasseSet5 = EnumSet.of(PlayerClass.SORCERER, PlayerClass.SPELLSINGER, PlayerClass.SPELLHOWLER);

    private static final EnumMap<PlayerClass, Set<PlayerClass>> subclassSetMap = new EnumMap<>(PlayerClass.class);
    private static final Set<PlayerClass> mainSubclassSet;

    static {
        final Set<PlayerClass> subclasses = Arrays.stream(PlayerClass.values())
                .filter(pc -> pc.level() == 3)
                .collect(Collectors.toSet());
        subclasses.removeAll(neverSubclassed);
        mainSubclassSet = Collections.unmodifiableSet(subclasses);
        for (PlayerClass pc : subclasseSet1) subclassSetMap.put(pc, subclasseSet1);
        for (PlayerClass pc : subclasseSet2) subclassSetMap.put(pc, subclasseSet2);
        for (PlayerClass pc : subclasseSet3) subclassSetMap.put(pc, subclasseSet3);
        for (PlayerClass pc : subclasseSet4) subclassSetMap.put(pc, subclasseSet4);
        for (PlayerClass pc : subclasseSet5) subclassSetMap.put(pc, subclasseSet5);
    }

    @Override
    public String[] getCommunityBoardCommands() {
        return COMMANDS;
    }

    @Override
    public boolean parseCommunityBoardCommand(String command, Player player) {
        if (command.equals("_bbssubclassmaster")) {
            String html = getMainPage(player);
            CommunityBoardHandler.separateAndSend(html, player);
            return true;
        } else if (command.startsWith("_bbssubclassmaster;add_subclass")) {
            String[] params = command.split(";");
            if (params.length == 3) {
                try {
                    int classId = Integer.parseInt(params[2]);
                    PlayerClass newClass = PlayerClass.getPlayerClass(classId);
                    PlayerClass baseClass = PlayerClass.getPlayerClass(player.getBaseClass());

                    if (player.getLevel() < MIN_PLAYER_LEVEL_FOR_SUBCLASS) {
                        player.sendMessage("╨Æ╤ï ╨┤╨╛╨╗╨╢╨╜╤ï ╨▒╤ï╤é╤î ╨╜╨╡ ╨╜╨╕╨╢╨╡ " + MIN_PLAYER_LEVEL_FOR_SUBCLASS + " ╤â╤Ç╨╛╨▓╨╜╤Å ╨┤╨╗╤Å ╨┤╨╛╨▒╨░╨▓╨╗╨╡╨╜╨╕╤Å ╤ü╨░╨▒╨║╨╗╨░╤ü╤ü╨░.");
                        return true;
                    }

                    if (player.getSubClasses().size() >= MAX_SUBCLASSES) {
                        player.sendMessage("╨Æ╤ï ╤â╨╢╨╡ ╨┤╨╛╤ü╤é╨╕╨│╨╗╨╕ ╨╗╨╕╨╝╨╕╤é╨░ ╤ü╨░╨▒╨║╨╗╨░╤ü╤ü╨╛╨▓.");
                        return true;
                    }

                    if (player.getBaseClass() == classId) {
                        player.sendMessage("╨¡╤é╨╛╤é ╨║╨╗╨░╤ü╤ü ╤Å╨▓╨╗╤Å╨╡╤é╤ü╤Å ╨▓╨░╤ê╨╕╨╝ ╨▒╨░╨╖╨╛╨▓╤ï╨╝ ╨╕ ╨╜╨╡ ╨╝╨╛╨╢╨╡╤é ╨▒╤ï╤é╤î ╤ü╨░╨▒╨║╨╗╨░╤ü╤ü╨╛╨╝.");
                        return true;
                    }

                    if (player.getSubClasses().containsKey(classId)) {
                        player.sendMessage("╨¡╤é╨╛╤é ╤ü╨░╨▒╨║╨╗╨░╤ü╤ü ╤â╨╢╨╡ ╨┤╨╛╨▒╨░╨▓╨╗╨╡╨╜.");
                        return true;
                    }

                    if (newClass.level() != 3) {
                        player.sendMessage("╨£╨╛╨╢╨╜╨╛ ╨▓╤ï╨▒╤Ç╨░╤é╤î ╤é╨╛╨╗╤î╨║╨╛ ╨║╨╗╨░╤ü╤ü 3-╨│╨╛ ╤â╤Ç╨╛╨▓╨╜╤Å ╨▓ ╨║╨░╤ç╨╡╤ü╤é╨▓╨╡ ╤ü╨░╨▒╨║╨╗╨░╤ü╤ü╨░.");
                        return true;
                    }

                    if (!validateClassId(baseClass, newClass)) {
                        player.sendMessage("╨Æ╤ï ╨╜╨╡ ╨╝╨╛╨╢╨╡╤é╨╡ ╨▓╤ï╨▒╤Ç╨░╤é╤î ╤ì╤é╨╛╤é ╨║╨╗╨░╤ü╤ü ╨▓ ╨║╨░╤ç╨╡╤ü╤é╨▓╨╡ ╤ü╨░╨▒╨║╨╗╨░╤ü╤ü╨░.");
                        return true;
                    }


                    ItemTemplate item = ItemData.getInstance().getTemplate(CommunityBoardConfig.SUBCLASS_BUY_ITEM_ID);
                    String itemName = (item != null) ? item.getName() : ("ID: " + CommunityBoardConfig.SUBCLASS_BUY_ITEM_ID);


                    if (player.getInventory().getInventoryItemCount(CommunityBoardConfig.SUBCLASS_BUY_ITEM_ID, -1) < CommunityBoardConfig.SUBCLASS_BUY_ITEM_COUNT) {
                        player.sendMessage("╨ö╨╗╤Å ╨┤╨╛╨▒╨░╨▓╨╗╨╡╨╜╨╕╤Å ╤ü╨░╨▒╨║╨╗╨░╤ü╤ü╨░ ╤é╤Ç╨╡╨▒╤â╨╡╤é╤ü╤Å " + CommunityBoardConfig.SUBCLASS_BUY_ITEM_COUNT + " " + itemName);
                        return true;
                    }


                    player.getInventory().destroyItemByItemId(ItemProcessType.BUY, CommunityBoardConfig.SUBCLASS_BUY_ITEM_ID, CommunityBoardConfig.SUBCLASS_BUY_ITEM_COUNT, player, null);
                    player.sendMessage("╨í╨░╨▒╨║╨╗╨░╤ü╤ü ╨╛╨┐╨╗╨░╤ç╨╡╨╜: " + CommunityBoardConfig.SUBCLASS_BUY_ITEM_COUNT + " " + itemName);

                    SubClassHolder sub = new SubClassHolder(classId, player.getTotalSubClasses() + 1);
                    sub.setLevel((byte) BASE_SUBCLASS_LEVEL);
                    sub.setExp(ExperienceData.getInstance().getExpForLevel(BASE_SUBCLASS_LEVEL));
                    sub.setSp(0);
                    player.getSubClasses().put(sub.getClassIndex(), sub);
                    try (Connection con = DatabaseFactory.getConnection();
                         PreparedStatement ps = con.prepareStatement("INSERT INTO character_subclasses (charId, class_id, exp, sp, level, class_index) VALUES (?, ?, ?, ?, ?, ?)")) {
                        ps.setInt(1, player.getObjectId());
                        ps.setInt(2, classId);
                        ps.setLong(3, sub.getExp());
                        ps.setLong(4, sub.getSp());
                        ps.setInt(5, sub.getLevel());
                        ps.setInt(6, sub.getClassIndex());
                        ps.executeUpdate();
                    } catch (Exception e) {
                        LOGGER.warning("╨₧╤ê╨╕╨▒╨║╨░ ╨┐╤Ç╨╕ ╤ü╨╛╤à╤Ç╨░╨╜╨╡╨╜╨╕╨╕ ╤ü╨░╨▒╨║╨╗╨░╤ü╤ü╨░ ╨┤╨╗╤Å " + player.getName() + ": " + e.getMessage());
                    }
                    player.setActiveClass(sub.getClassIndex());
                    player.broadcastUserInfo();
                    player.sendMessage("╨í╨░╨▒╨║╨╗╨░╤ü╤ü " + ClassListData.getInstance().getClass(newClass).getClassName() + " ╤â╤ü╨┐╨╡╤ê╨╜╨╛ ╨┤╨╛╨▒╨░╨▓╨╗╨╡╨╜.");
                    String html = getMainPage(player);
                    CommunityBoardHandler.separateAndSend(html, player);
                    return true;

                } catch (NumberFormatException e) {
                    player.sendMessage("╨₧╤ê╨╕╨▒╨║╨░ ╨▓ ╨┐╨░╤Ç╨░╨╝╨╡╤é╤Ç╨░╤à ╨║╨╛╨╝╨░╨╜╨┤╤ï.");
                }
            }
        }

        else if (command.startsWith("_bbssubclassmaster;remove_subclass")) {
            String[] params = command.split(";");
            if (params.length == 3) {
                try {
                    int classIndex = Integer.parseInt(params[2]);

                    if (classIndex == 0) {
                        player.sendMessage("╨¥╨╡╨╗╤î╨╖╤Å ╤â╨┤╨░╨╗╨╕╤é╤î ╨╛╤ü╨╜╨╛╨▓╨╜╨╛╨╣ ╨║╨╗╨░╤ü╤ü.");
                        return true;
                    }

                    if (!player.getSubClasses().containsKey(classIndex)) {
                        player.sendMessage("╨í╨░╨▒╨║╨╗╨░╤ü╤ü ╨╜╨╡ ╨╜╨░╨╣╨┤╨╡╨╜.");
                        return true;
                    }

                    if (player.getActiveClass() == classIndex) {
                        player.setActiveClass(0);
                        player.sendMessage("╨Æ╤ï ╨▓╨╡╤Ç╨╜╤â╨╗╨╕╤ü╤î ╨╜╨░ ╨╛╤ü╨╜╨╛╨▓╨╜╨╛╨╣ ╨║╨╗╨░╤ü╤ü, ╤é╨░╨║ ╨║╨░╨║ ╤â╨┤╨░╨╗╤Å╨╡╨╝╤ï╨╣ ╤ü╨░╨▒╨║╨╗╨░╤ü╤ü ╨▒╤ï╨╗ ╨░╨║╤é╨╕╨▓╨╡╨╜.");
                    }

                    player.getSubClasses().remove(classIndex);

                    try (Connection con = DatabaseFactory.getConnection();
                         PreparedStatement ps = con.prepareStatement("DELETE FROM character_subclasses WHERE charId = ? AND class_index = ?")) {
                        ps.setInt(1, player.getObjectId());
                        ps.setInt(2, classIndex);
                        ps.executeUpdate();
                    } catch (Exception e) {
                        LOGGER.warning("╨₧╤ê╨╕╨▒╨║╨░ ╨┐╤Ç╨╕ ╤â╨┤╨░╨╗╨╡╨╜╨╕╨╕ ╤ü╨░╨▒╨║╨╗╨░╤ü╤ü╨░ ╤â " + player.getName() + ": " + e.getMessage());
                    }

                    player.broadcastUserInfo();
                    player.sendMessage("╨í╨░╨▒╨║╨╗╨░╤ü╤ü ╤â╤ü╨┐╨╡╤ê╨╜╨╛ ╤â╨┤╨░╨╗╤æ╨╜.");

                    String html = getMainPage(player);
                    CommunityBoardHandler.separateAndSend(html, player);
                    return true;

                } catch (NumberFormatException e) {
                    player.sendMessage("╨₧╤ê╨╕╨▒╨║╨░ ╨▓ ╨┐╨░╤Ç╨░╨╝╨╡╤é╤Ç╨░╤à ╨║╨╛╨╝╨░╨╜╨┤╤ï.");
                }
            }
        }

        else if (command.equals("_bbssubclassmaster;change_to_base")) {
            if (player.getClassIndex() == 0) {
                player.sendMessage("╨Æ╤ï ╤â╨╢╨╡ ╨╜╨░ ╨╛╤ü╨╜╨╛╨▓╨╜╨╛╨╝ ╨║╨╗╨░╤ü╤ü╨╡.");
            } else {
                player.setActiveClass(0); // ╨┐╨╡╤Ç╨╡╨║╨╗╤Ä╤ç╨░╨╡╨╝ ╨╜╨░ ╨▒╨░╨╖╨╛╨▓╤ï╨╣ ╨║╨╗╨░╤ü╤ü ╤ü ╨╕╨╜╨┤╨╡╨║╤ü╨╛╨╝ 0
                player.broadcastUserInfo();
                player.sendMessage("╨Æ╤ï ╨▓╨╡╤Ç╨╜╤â╨╗╨╕╤ü╤î ╨╜╨░ ╨╛╤ü╨╜╨╛╨▓╨╜╨╛╨╣ ╨║╨╗╨░╤ü╤ü.");
            }

            String html = getMainPage(player);
            CommunityBoardHandler.separateAndSend(html, player);
            return true;
        }
        return false;
    }

    private String getMainPage(Player player) {
        StringBuilder html = new StringBuilder();
        PlayerClass baseClass = PlayerClass.getPlayerClass(player.getBaseClass());

        html.append("<html><body><center>");
        html.append("<br><br>");
        html.append("<table border=\"0\" cellspacing=\"0\" cellpadding=\"0\" width=\"755\">");
        html.append("<tr><td width=\"755\" align=\"center\" valign=\"top\">");
        html.append("<font name=\"hs12\" color=\"CDB67F\">╨í╨░╨▒╨║╨╗╨░╤ü╤ü ╨£╨░╤ü╤é╨╡╤Ç</font>");
        html.append("</td></tr></table>");
        html.append("<br><br>");

        if (!CommunityBoardConfig.SUBCLASS_MASTER_BOARD) {
            html.append("<font color=\"FF5555\">╨í╨░╨▒╨║╨╗╨░╤ü╤ü ╨╝╨░╤ü╤é╨╡╤Ç ╨╛╤é╨║╨╗╤Ä╤ç╨╡╨╜!</font>");
            html.append("</center></body></html>");
            return html.toString();
        }

        if (player.getSubClasses().size() >= MAX_SUBCLASSES) {
            html.append("<font color=\"AAAAAA\">╨Æ╤ï ╤â╨╢╨╡ ╨┤╨╛╨▒╨░╨▓╨╕╨╗╨╕ ╨╝╨░╨║╤ü╨╕╨╝╤â╨╝ ╤ü╨░╨▒╨║╨╗╨░╤ü╤ü╨╛╨▓.</font><br>");
        } else {
            html.append("╨Æ╤ï╨▒╨╡╤Ç╨╕╤é╨╡ ╤ü╨░╨▒╨║╨╗╨░╤ü╤ü ╨┤╨╗╤Å ╨┤╨╛╨▒╨░╨▓╨╗╨╡╨╜╨╕╤Å:<br><br>");
            ItemTemplate item = ItemData.getInstance().getTemplate(CommunityBoardConfig.SUBCLASS_BUY_ITEM_ID);
            String itemName = (item != null) ? item.getName() : ("ID: " + CommunityBoardConfig.SUBCLASS_BUY_ITEM_ID);
            String itemIcon = (item != null) ? item.getIcon() : "icon.default_icon";

            html.append("<table cellpadding=\"0\" cellspacing=\"0\" border=\"0\"><tr>");
            html.append("<td><img src=\"").append(itemIcon).append("\" width=\"32\" height=\"32\" style=\"vertical-align: middle;\"></td>");
            html.append("<td style=\"padding-left: 8px; vertical-align: middle; white-space: nowrap;\">");
            html.append("&nbsp; ╨ó╤Ç╨╡╨▒╤â╨╡╤é╤ü╤Å: ").append(CommunityBoardConfig.SUBCLASS_BUY_ITEM_COUNT).append(" ").append(itemName);
            html.append("</td>");
            html.append("</tr></table><br><br>");

            int colCount = 0;
            html.append("<table border=\"0\" cellspacing=\"0\" cellpadding=\"2\" width=\"755\">");

            for (PlayerClass possible : mainSubclassSet) {
                if (player.getSubClasses().containsKey(possible.getId())) continue;
                if (player.getBaseClass() == possible.getId()) continue;
                if (player.getActiveClass() == possible.getId()) continue;
                if (!validateClassId(baseClass, possible)) continue;

                if (colCount % 4 == 0) {
                    if (colCount != 0) html.append("</tr>");
                    html.append("<tr>");
                }

                String className = ClassListData.getInstance().getClass(possible).getClassName();

                html.append("<td fixwidth=\"180\" align=\"center\" valign=\"top\">");
                html.append("<button value=\"").append(className)
                        .append("\" action=\"bypass -h _bbssubclassmaster;add_subclass;")
                        .append(possible.getId())
                        .append("\" back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\" width=\"160\" height=\"28\" />");
                html.append("</td>");

                colCount++;
            }

            if (colCount > 0) html.append("</tr>");
            html.append("</table>");
        }

        html.append("<br><br>");
        html.append("<table border=\"0\" cellspacing=\"0\" cellpadding=\"2\" bgcolor=\"2E2E2E\" width=\"755\" style=\"border:1px solid #CDB67F;\">");
        html.append("<tr><td align=\"center\"><font color=\"CDB67F\"><b>╨Æ╨░╤ê╨╕ ╤ü╨░╨▒╨║╨╗╨░╤ü╤ü╤ï (╨┤╨╗╤Å ╤â╨┤╨░╨╗╨╡╨╜╨╕╤Å):</b></font></td></tr>");
        html.append("</table><br>");

        html.append("<table border=\"0\" cellspacing=\"0\" cellpadding=\"2\" width=\"755\">");

        for (SubClassHolder sub : player.getSubClasses().values()) {
            PlayerClass pClass = PlayerClass.getPlayerClass(sub.getClassIndex());
            String className = ClassListData.getInstance().getClass(pClass).getClassName();

            html.append("<tr>");
            html.append("<td fixwidth=\"600\" align=\"left\" valign=\"top\"><font color=\"FFFFFF\">")
                    .append(className).append(" (╤â╤Ç╨╛╨▓╨╡╨╜╤î ").append(sub.getLevel()).append(")</font></td>");

            if (sub.getClassIndex() != 0) {
                html.append("<td fixwidth=\"150\" align=\"center\" valign=\"top\">");
                html.append("<button value=\"╨ú╨┤╨░╨╗╨╕╤é╤î\" action=\"bypass -h _bbssubclassmaster;remove_subclass;")
                        .append(sub.getClassIndex())
                        .append("\" back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\" width=\"74\" height=\"25\" />");
                html.append("</td>");
            } else {
                html.append("<td fixwidth=\"150\"></td>");
            }

            html.append("</tr>");
        }

        html.append("</table>");

        html.append("<br>");
        html.append("<table border=\"0\" cellspacing=\"0\" cellpadding=\"2\" width=\"755\">");
        html.append("<tr><td align=\"center\">");
        html.append("<button value=\"╨í╨╝╨╡╨╜╨╕╤é╤î ╨╜╨░ ╨╛╤ü╨╜╨╛╨▓╨╜╨╛╨╣ ╨║╨╗╨░╤ü╤ü\" action=\"bypass -h _bbssubclassmaster;change_to_base\" back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\" width=\"180\" height=\"30\" />");
        html.append("</td></tr><tr><td align=\"center\">");
        html.append("<button value=\"╨¥╨░╨╖╨░╨┤\" action=\"bypass -h _bbshome\" back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\" width=\"180\" height=\"30\" />");
        html.append("</td></tr></table>");

        html.append("</center></body></html>");
        return html.toString();
    }

    private static boolean validateClassId(PlayerClass baseClass, PlayerClass newClass) {
        if (baseClass == null || newClass == null || baseClass.getRace() == null || newClass.getRace() == null) {
            return false;
        }

        if (neverSubclassed.contains(newClass)) {
            return false;
        }

        Race baseRace = baseClass.getRace();
        Race newRace = newClass.getRace();

        if (baseRace == Race.KAMAEL && newRace != Race.KAMAEL) {
            return false;
        }
        if (baseRace != Race.KAMAEL && newRace == Race.KAMAEL) {
            return false;
        }

        if ((baseRace == Race.ELF && newRace == Race.DARK_ELF) || (baseRace == Race.DARK_ELF && newRace == Race.ELF)) {
            return false;
        }

        Set<PlayerClass> baseGroup = subclassSetMap.get(baseClass);
        Set<PlayerClass> newGroup = subclassSetMap.get(newClass);
        if (baseGroup != null && baseGroup.equals(newGroup)) {
            return false;
        }

        return mainSubclassSet.contains(newClass);
    }
}
