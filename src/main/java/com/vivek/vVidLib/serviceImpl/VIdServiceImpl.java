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

import java.util.HashSet;
import java.util.Set;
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
	 * TODO: make this locking object specific to node.state() value.
	 * */
	@Autowired
	volatile VId lockingVId;

	/**
	 * TODO: VId per node and within node -> per state
	 * */
	@Getter
	@Setter
	volatile VId vId;

	// TODO: configs-specific-state to be maintained as in list form.
	// separate list for every Node.
	@Getter
	@Setter
	volatile AtomicReference<VIdState> state;

	public Set<String> getVIdInBulk(@Valid InitializerDto dto) {
		synchronized (lockingVId) {

			System.out.println("\n\n vIdGenerator = " + vIdGenerator.hashCode() + "==" + vIdGenerator.toString() + "\n"
					+ "VId from previous is = " + vId);
			System.out.println("received dto =" + dto.getVIdCountToGenerate() + " for file =" + dto.getSaveIntoFile());

			if (vId != null) {
				System.out.println(
						"Prepopulated db-calls in generation-process is : " + vId.getTotalNumberOfDbCallsTillNow());
			}

			Set<String> set = new HashSet<String>();

			for (int i = 0; i < dto.getVIdCountToGenerate(); i++) {
				if (i % 500 == 0)
					System.out.println(" processed" + i);
				
				getVIdWithState(dto);
				
				if(set.contains(vId.getVid())) {
					System.out.println("FATAL ERROR-- duplicate VId during generation in Bulk" + vId);
					System.exit(1);
				}
				
				set.add(vId.getVid());

				if(i==0)
				{
					System.out.println("Sequencer choice" + vId.getSequencer().getSeqC());
					System.out.println("shuffling choices - T= " + vId.getTimer().getShufflingChoice() + "S= "
							+ vId.getSequencer().getShufflingChoice() + "R= " + vId.getRandomizer().getShufflingChoice());

					// System.out.println("assembling choice" + vId.getAssemblingChoice());
					System.out.println("shuffling choice in assembly" + vId.getShufflingChoiceInAssembly());
					// System.out.println("assemblingChoice: " + dto.getAssemblingChoice());
				}


				
			}
			return set;
		}
	}

	// call to this function arrives from within synchronized block.
	private VId getVIdWithState(InitializerDto dto) {

		VIdUtility.validateDto(dto);

		if (vId == null && dto.getProfilesBasedOnkKey() == KeyChoice.PROFILES_WITH_KEY) {
			state = new AtomicReference<VIdState>(null);
			vId = vIdGenerator.checkAndLoad(vId, state);
			System.out.println("vId after checkAndLoad = " + vId);
		}

		vId = vIdGenerator.getNext(dto, vId, state);

		return vId;

	}

	@Override
	public String getVId(@Valid InitializerDto dto) {
		synchronized (lockingVId) {

			System.out.println("\n\n vIdGenerator = " + vIdGenerator.hashCode() + "==" + vIdGenerator.toString() + "\n"
					+ "VId from previous is = " + vId);
			System.out.println("received dto =" + dto.getVIdCountToGenerate() + " for file =" + dto.getSaveIntoFile());

			if (vId != null) {
				System.out.println(
						"Prepopulated db-calls in generation-process is : " + vId.getTotalNumberOfDbCallsTillNow());
			}

			return getVIdWithState(dto).getVid();
		}
	}

}
