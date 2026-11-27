/*
*     TO CORPORATE ARCHITECTS, ENGINEERING TEAMS, AND INDEPENDENT RE-IMPLEMENTORS: <br>
*   ⚠️Read Legal And Commercial Compliance Notice from link below⚠️ <br>
*     https://github.com/vivekFuneesh/VId/blob/master/Legal%20and%20Commercial%20Compliance%20Notice.md
*/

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

package com.vivek.vVidLib.serviceImpl;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vivek.vVidLib.models.InitializerDto;
import com.vivek.vVidLib.models.KeyChoice;
import com.vivek.vVidLib.models.VId;
import com.vivek.vVidLib.models.VIdState;
import com.vivek.vVidLib.service.VIdService;
import com.vivek.vVidLib.utility.Uniqueness_Check_Program;
import com.vivek.vVidLib.utility.VIdUtility;

import lombok.Getter;
import lombok.Setter;

@Component
public class VIdServiceImpl implements VIdService {

	@Autowired
	VIdGenerator vIdGenerator;

	@Autowired
	ObjectMapper objectMapper;

	/**
	 * TODO: make this locking object specific to node value.
	 * */
	@Autowired
	volatile VId lockingVId;

	/**
	 * TODO: VId per state.
	 * */
	@Getter
	@Setter
	volatile VId vId;
	
	//TODO: configs-specific-state to be maintained as in list form.
	@Getter
	@Setter
	volatile AtomicReference<VIdState> state;

	@Override
	public String getVId(@Valid InitializerDto dto) {

		synchronized (lockingVId) {

			System.out.println("\n\n vIdGenerator = " + vIdGenerator.hashCode() + "==" + vIdGenerator.toString() + "\n"
					+ "VId from previous is = " + vId);
			System.out.println("received dto =" + dto.getVIdCountToGenerate() + " for file =" + dto.getSaveIntoFile());

			if(vId!=null) {
				System.out.println(
					"Prepopulated db-calls in generation-process is : " + vId.getTotalNumberOfDbCallsTillNow());
			}
			// return vIdGenerator.getNext().getVid();
			Map<String, VId> map = new HashMap<>();

			try {

				VIdUtility.validateDto(dto);
				
				if (vId == null && dto.getProfilesBasedOnkKey() == KeyChoice.PROFILES_WITH_KEY) {
					state = new AtomicReference<VIdState>(null);
					vId = vIdGenerator.checkAndLoad(vId, state);
					System.out.println("vId after checkAndLoad = "+ vId);
				}

				File file = new File(dto.getSaveIntoFile() + "_" + dto.getVIdCountToGenerate() + ".txt");
				if (!file.exists()) {
					file.createNewFile();
				}

				BufferedWriter writer = new BufferedWriter(new FileWriter(file, true));

				for (int i = 0; i < Integer.valueOf(dto.getVIdCountToGenerate()); i++) {

					if (i % 500 == 0)
						System.out.println(" processed" + i);
					vId = vIdGenerator.getNext(dto, vId, state);

					saveInFile(i, vId, map, writer, file);

				}

				closeWriterAndCheckUniqueness(writer, file);
			} catch (Exception er) {
				er.printStackTrace();
				System.exit(0);
			}
			return "DONE";
		}
	}

	private void closeWriterAndCheckUniqueness(BufferedWriter writer, File file) throws IOException {
		System.out.println("All are unique" + String.valueOf(vId.getTotalNumberOfDbCallsTillNow()));
		writer.newLine();
		writer.append("Total Database Calls Made (Dynamic Key Updated) : "
				+ String.valueOf(vId.getTotalNumberOfDbCallsTillNow()));

		writer.flush();
		writer.close();

		Uniqueness_Check_Program.main(new String[] { file.toPath().toString() });

	}

	void saveInFile(int i, VId vId, Map<String, VId> map, BufferedWriter writer, File file) throws IOException {

		if (i < 2) {
//			System.out.println("\nvid generated with i=" + i + "\n" + vId + "\n");
		}

		if (i == 0) {
			System.out.println("Sequencer choice" + vId.getSequencer().getSeqC());
			System.out.println("shuffling choice" + vId.getTimer().getShufflingChoice() + " "
					+ vId.getSequencer().getShufflingChoice() + " " + vId.getRandomizer().getShufflingChoice());

			// System.out.println("assembling choice" + vId.getAssemblingChoice());
			System.out.println("shuffling choice in assembly" + vId.getShufflingChoiceInAssembly());
			// System.out.println("assemblingChoice: " + dto.getAssemblingChoice());
		}

		// System.out.println("DB calls" +
		// String.valueOf(vIdGenerator.getNumberOfDatabaseCalls()));

		if (map.get(vId.getVid()) != null) {
			System.out.println("Duplicate: " + vId.getVid());

			System.out.println(objectMapper.writeValueAsString(map.get(vId.getVid())));
			System.out.println(objectMapper.writeValueAsString(vId));
			System.exit(0);
		} else {
			writer.newLine();
			writer.append(vId.getVid() + "    " + (i + 1));
			writer.flush();
			map.put(vId.getVid(), vId);
		}

	}

}
