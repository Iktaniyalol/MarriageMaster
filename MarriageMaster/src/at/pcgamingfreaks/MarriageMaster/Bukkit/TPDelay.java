/*
 *   Copyright (C) 2026 GeorgH93
 *
 *   This program is free software: you can redistribute it and/or modify
 *   it under the terms of the GNU General Public License as published by
 *   the Free Software Foundation, either version 3 of the License, or
 *   (at your option) any later version.
 *
 *   This program is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 *   GNU General Public License for more details.
 *
 *   You should have received a copy of the GNU General Public License
 *   along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package at.pcgamingfreaks.MarriageMaster.Bukkit;

import net.milkbowl.vault.chat.Chat;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.Locale;
import java.util.Map;

public class TPDelay
{
	private final MarriageMaster plugin;
	private Chat chat = null;

	public TPDelay(final MarriageMaster plugin)
	{
		this.plugin = plugin;
	}

	public long getDelayTicks(final Player player)
	{
		double delay = plugin.getConfiguration().getTPDelayTime();
		if(player != null)
		{
			final Map<String, Double> ranks = plugin.getConfiguration().getTPDelayRanks();
			if(!ranks.isEmpty())
			{
				final String group = getGroup(player, ranks);
				if(group != null)
				{
					final Double rankDelay = ranks.get(group);
					if(rankDelay != null) delay = rankDelay;
				}
			}
		}
		return (long) Math.round(delay * 20.0);
	}

	private String getGroup(final Player player, final Map<String, Double> ranks)
	{
		if(chat == null)
		{
			if(!Bukkit.getPluginManager().isPluginEnabled("Vault")) return null;
			final RegisteredServiceProvider<Chat> rsp = Bukkit.getServicesManager().getRegistration(Chat.class);
			if(rsp == null) return null;
			chat = rsp.getProvider();
		}
		try
		{
			final String primary = chat.getPrimaryGroup(player);
			if(primary != null && ranks.containsKey(primary.toLowerCase(Locale.ROOT)))
			{
				return primary.toLowerCase(Locale.ROOT);
			}
			String match = null;
			for(final String key : ranks.keySet())
			{
				if(chat.playerInGroup(player, key)) match = key;
			}
			return match;
		}
		catch(final Exception ignored)
		{
			return null;
		}
	}
}
