/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.shatteredpixel.shatteredpixeldungeon.items.bags;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

//holds spare melee weapons (guns and bows included) and armor
//adapted from Magic Ling Pixel Dungeon's KingBag (GPLv3)
public class EquipmentBag extends Bag {

	{
		image = ItemSpriteSheet.EQUIPMENT_BAG;
	}

	@Override
	public boolean canHold( Item item ) {
		if ((item instanceof MeleeWeapon && !(item instanceof MagesStaff)) || item instanceof Armor){
			return super.canHold(item);
		} else {
			return false;
		}
	}

	public int capacity(){
		return 48; //one less than the backpack, as the bag itself takes a slot in the bag window
	}

	@Override
	public int value() {
		return 30;
	}

}
