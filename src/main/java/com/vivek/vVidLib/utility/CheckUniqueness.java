/**
 * VVId (VId), Vivek's Id or Vivek's virtual Id is a technique  or algorithm to generate 
 * unique, random, trackless & storageless(no storage is required to keep track of them) IDs (strings, numbers, symbols etc.).
 *     Copyright (C) 2020  Vivek Mangla
 * 
 *     This program is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 * 
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 * 
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 * 
 *     To connect with author, possible way to reach is via email 
 *     vivek.funeesh@gmail.com 
 * */

package com.vivek.vVidLib.utility;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

@Component
public class CheckUniqueness {

	public static void saveInFileWithUniqueCheck(Set<String> vIdSet, String fileName, int totalNumberOfDbCallsTillNow)
			throws IOException {

		File file = new File(fileName);
		if (!file.exists()) {
			file.createNewFile();
		}

		BufferedWriter writer = new BufferedWriter(new FileWriter(file, true));
		Iterator<String> vIdIterator = vIdSet.iterator();

		String vId;
		int i = 0;

		while (vIdIterator.hasNext()) {

			vId = vIdIterator.next();

			writer.newLine();
			writer.append(vId + "    " + (++i));
			writer.flush();
		}

		writer.newLine();
		writer.append("Total Database Calls Made Till Now (Dynamic Key Updated) : " + totalNumberOfDbCallsTillNow);

		writer.flush();
		writer.close();

		checkUniquenessInFile(fileName);

	}

	public static void checkUniquenessInFile(String fileName) throws IOException {

		File file = new File(fileName);

		if (!file.exists()) {
			System.out.println("File doesn't exist " + file);
			System.exit(0);
		}

		Map<String, Integer> map = new HashMap<>();
		String str;
		int count = 0;

		BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file.getAbsoluteFile())));

		while (br.ready()) {
			str = br.readLine();
			if (str == null || str.trim().length() == 0) {
				System.out.println("----read string is----" + str + " in file");
			} else if (!str.startsWith("Total Database")) {
				str = str.split(" ")[0];

				if (map.get(str) != null) {
					System.out.println("--FATAL ERROR--\n\tDuplicate VId:: " + str + " count = " + count);
					System.exit(0);
				} else {
					map.put(str, 1);
					count++;
				}

			}
			//
		}
		System.out.println(map.size() + " " + map.entrySet().stream().findFirst().get());
		br.close();
		System.out.println("File processed is " + fileName + " total count till now is " + count);

		System.out.println("\n--Inside File " + fileName + ", all are Unique--");

	}

}
