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

package com.vivek.vVidLib;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.MethodMode;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vivek.vVidLib.controller.VIdController;
import com.vivek.vVidLib.models.InitializerDto;
import com.vivek.vVidLib.models.KeyChoice;
import com.vivek.vVidLib.models.SequencerChoice;
import com.vivek.vVidLib.models.ShufflingChoice;
import com.vivek.vVidLib.repository.VIdStateRepo;
import com.vivek.vVidLib.service.VIdService;
import com.vivek.vVidLib.serviceImpl.VIdGenerator;
import com.vivek.vVidLib.serviceImpl.VIdServiceImpl;
import com.vivek.vVidLib.utility.CheckUniqueness;
import com.vivek.vVidLib.utility.VIdUtility;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(OrderAnnotation.class)
class VVidLibApplicationTests {

	@Autowired
	VIdService sampleService;

	private InitializerDto dto;

	@Autowired(required = false)
	VIdStateRepo repo;

	@Autowired
	VIdGenerator vIdGenerator;

	@Autowired
	ObjectMapper om;

	@Autowired
	TestRestTemplate testRestTemplate;

	@Autowired
	VIdController vIdController;

	@Test
	void contextLoads() throws IOException {
	}

	@BeforeEach
	void initialize() throws IOException {

		dto = new InitializerDto();
		// F
		dto.setSequencerChoice(SequencerChoice.FAST);

		// {P,Fi,Fi}
		dto.setSequencerShufflingChoice(ShufflingChoice.RANDOM_PLACE_MAPPINGS);
		dto.setRandomizerShufflingChoice(ShufflingChoice.FIXED_POSITIONS);
		dto.setTimerShufflingChoice(ShufflingChoice.FIXED_POSITIONS);

		// 2
		// dto.setAssemblingChoice(AssemblingChoice.MIX_TIMER_SEQUENCER_RANDOMIZER);
		dto.setMixRandomizerInAssembly(true);
		dto.setMixSequencerInAssembly(true);
		dto.setMixTimerInAssembly(true);

		// P
		dto.setShufflingChoiceInAssembly(ShufflingChoice.RANDOM_PLACE_MAPPINGS);

		// keyChoice
		dto.setProfilesBasedOnkKey(KeyChoice.PROFILES_WITH_KEY);

		dto.setTimerPrecision(Integer.MAX_VALUE);
		// by-default timer's initial number of symbols value is automatically 0.
	}

	@Test
	@Order(1)
	void testSF2P() throws IOException {
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);
		repo.deleteAll();

		dto.setSequencerChoice(SequencerChoice.SLOW);
		dto.setVIdCountToGenerate(2000);

		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet, "SF2P_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@Order(2)
	void testSF2Fi() throws IOException {
		repo.deleteAll();
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);

		dto.setSequencerChoice(SequencerChoice.SLOW);
		dto.setShufflingChoiceInAssembly(ShufflingChoice.FIXED_POSITIONS);

		dto.setVIdCountToGenerate(2000);

		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet, "SF2Fi_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@Order(3)
	void testSF2Fi_2Nd_Call() throws IOException {

		// simulate restart of application. Generators, shufflers, adjust&Updators,
		// assembler don't have any state
		// as they simply process received vId and it's components via functions, so
		// they are not required
		// to renew using new.

		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);

		dto.setVIdCountToGenerate(2000);
		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet, "SF2Fi_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@Order(4)
	void testFF2Fi() throws IOException {
		repo.deleteAll();
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);

		dto.setSequencerChoice(SequencerChoice.FAST);
		dto.setRandomizerShufflingChoice(ShufflingChoice.RANDOM_PLACE_MAPPINGS);
		dto.setShufflingChoiceInAssembly(ShufflingChoice.FIXED_POSITIONS);

		dto.setVIdCountToGenerate(2000);
		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet, "FF2Fi_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@Order(5)
	void testFF2P() throws IOException {
		repo.deleteAll();
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);

		dto.setSequencerChoice(SequencerChoice.FAST);
		dto.setShufflingChoiceInAssembly(ShufflingChoice.RANDOM_PLACE_MAPPINGS);

		dto.setVIdCountToGenerate(2000);
		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet, "FF2P_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@Order(6)
	void testSP1Fi() throws IOException {
		repo.deleteAll();
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);

		dto.setSequencerChoice(SequencerChoice.SLOW);
//		dto.setAssemblingChoice(AssemblingChoice.MIX_ONLY_TIMER_SEQUENCER);
		dto.setMixRandomizerInAssembly(false);
//		dto.setMixSequencerInAssembly(true);
//		dto.setMixTimerInAssembly(true);

		dto.setShufflingChoiceInAssembly(ShufflingChoice.FIXED_POSITIONS);

		dto.setVIdCountToGenerate(2000);
		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet, "SP1Fi_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@Order(7)
	void testSP1P() throws IOException {
		repo.deleteAll();
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);

		dto.setSequencerChoice(SequencerChoice.SLOW);
		// dto.setAssemblingChoice(AssemblingChoice.MIX_ONLY_TIMER_SEQUENCER);
		dto.setShufflingChoiceInAssembly(ShufflingChoice.RANDOM_PLACE_MAPPINGS);
		dto.setMixRandomizerInAssembly(false);
//		dto.setMixSequencerInAssembly(true);
//		dto.setMixTimerInAssembly(true);

		dto.setVIdCountToGenerate(2000);
		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet, "SP1P_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@Order(8)
	void testFP1P() throws IOException {
		repo.deleteAll();
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);

		dto.setSequencerChoice(SequencerChoice.FAST);
//		dto.setAssemblingChoice(AssemblingChoice.MIX_ONLY_TIMER_SEQUENCER);
		dto.setMixRandomizerInAssembly(false);
//		dto.setMixSequencerInAssembly(true);
//		dto.setMixTimerInAssembly(true);

		dto.setShufflingChoiceInAssembly(ShufflingChoice.RANDOM_PLACE_MAPPINGS);

		dto.setTimerShufflingChoice(ShufflingChoice.RANDOM_PLACE_MAPPINGS);
		dto.setVIdCountToGenerate(2000);
		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet, "FP1P_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@Order(9)
	void testFP1P_2nd_Call() throws IOException {

		// simulate restart of application.
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);

		dto.setVIdCountToGenerate(2000);
		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet, "FP1P_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@Order(10)
	void testFP1Fi() throws IOException {
		repo.deleteAll();
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);

		dto.setSequencerChoice(SequencerChoice.FAST);
//		dto.setAssemblingChoice(AssemblingChoice.MIX_ONLY_TIMER_SEQUENCER);
		dto.setMixRandomizerInAssembly(false);
//		dto.setMixSequencerInAssembly(true);
//		dto.setMixTimerInAssembly(true);

		dto.setShufflingChoiceInAssembly(ShufflingChoice.FIXED_POSITIONS);

		dto.setSequencerShufflingChoice(ShufflingChoice.FIXED_POSITIONS);
		dto.setVIdCountToGenerate(2000);
		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet, "FP1Fi_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@Order(11)
	void testFP1Fi_2nd_Call() throws IOException {

		// simulate restart of application.
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);

		dto.setVIdCountToGenerate(2000);
		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet, "FP1Fi_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@Order(12)
	void testFP0() throws IOException {
		repo.deleteAll();
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);

		dto.setSequencerChoice(SequencerChoice.FAST);
//		dto.setAssemblingChoice(AssemblingChoice.NO_MIXING);
		dto.setMixRandomizerInAssembly(false);
		dto.setMixSequencerInAssembly(false);
		dto.setMixTimerInAssembly(false);

		dto.setShufflingChoiceInAssembly(ShufflingChoice.FIXED_POSITIONS);

		dto.setSequencerShufflingChoice(ShufflingChoice.FIXED_POSITIONS);
		dto.setTimerShufflingChoice(ShufflingChoice.RANDOM_PLACE_MAPPINGS);
		dto.setRandomizerShufflingChoice(ShufflingChoice.RANDOM_PLACE_MAPPINGS);

		dto.setVIdCountToGenerate(2000);
		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet, "FP0_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@Order(13)
	void testFP0_2Nd_Call() throws IOException {

		// simulate restart of application.
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);

		dto.setVIdCountToGenerate(2000);
		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet, "FP0_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@Order(14)
	void testSP0() throws IOException {
		repo.deleteAll();
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);

		dto.setSequencerChoice(SequencerChoice.SLOW);
		// dto.setAssemblingChoice(AssemblingChoice.NO_MIXING);
		dto.setMixRandomizerInAssembly(false);
		dto.setMixSequencerInAssembly(false);
		dto.setMixTimerInAssembly(false);

		dto.setShufflingChoiceInAssembly(ShufflingChoice.FIXED_POSITIONS);

		dto.setSequencerShufflingChoice(ShufflingChoice.FIXED_POSITIONS);
		dto.setTimerShufflingChoice(ShufflingChoice.RANDOM_PLACE_MAPPINGS);
		dto.setRandomizerShufflingChoice(ShufflingChoice.RANDOM_PLACE_MAPPINGS);
		dto.setVIdCountToGenerate(2000);
		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet, "SP0_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@Order(15)
	void testSP0_2Nd_Call() throws IOException {

		// simulate restart of application.
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);

		dto.setVIdCountToGenerate(2000);
		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet, "SP0_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	/**
	 * Modifying initial number of symbols in for timer to go for maximum length.
	 * No need to set Basetime as 0 for maxLength. Just set precision to 0 and initial number symbols calculated
	 * from current-time.
	 * */
	@Test
	@Order(16)
	void test_MaxLenT_FFi2P_Precision_0_Max_Length_Timer() throws IOException {
		repo.deleteAll();
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);

		dto.setSequencerChoice(SequencerChoice.FAST);
//		dto.setAssemblingChoice(AssemblingChoice.MIX_TIMER_SEQUENCER_RANDOMIZER);

		dto.setSequencerShufflingChoice(ShufflingChoice.FIXED_POSITIONS);
		dto.setTimerShufflingChoice(ShufflingChoice.RANDOM_PLACE_MAPPINGS);
		dto.setRandomizerShufflingChoice(ShufflingChoice.RANDOM_PLACE_MAPPINGS);

		dto.setShufflingChoiceInAssembly(ShufflingChoice.RANDOM_PLACE_MAPPINGS);

		dto.setTimerPrecision(0);
		dto.setInitialNumberOfSymbolsInTimer(VIdUtility.convertToBitsWithBaseFromNumbers(
				BigInteger.valueOf(Instant.now().toEpochMilli()), BigInteger.valueOf(32)).size());

		dto.setVIdCountToGenerate(2000);
		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet, "MaxLenT-FFi2P_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@Order(17)
	void test_MaxLenT_FP2P_Precision_0_Max_Length_Timer() throws IOException {
		repo.deleteAll();
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);

		dto.setSequencerChoice(SequencerChoice.FAST);
//		dto.setAssemblingChoice(AssemblingChoice.MIX_TIMER_SEQUENCER_RANDOMIZER);
		dto.setShufflingChoiceInAssembly(ShufflingChoice.RANDOM_PLACE_MAPPINGS);

		dto.setSequencerShufflingChoice(ShufflingChoice.RANDOM_PLACE_MAPPINGS);
		dto.setTimerShufflingChoice(ShufflingChoice.RANDOM_PLACE_MAPPINGS);
		dto.setRandomizerShufflingChoice(ShufflingChoice.RANDOM_PLACE_MAPPINGS);

		dto.setTimerPrecision(0);
		dto.setInitialNumberOfSymbolsInTimer(VIdUtility.convertToBitsWithBaseFromNumbers(
				BigInteger.valueOf(Instant.now().toEpochMilli()), BigInteger.valueOf(32)).size());

		dto.setVIdCountToGenerate(2000);
		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet, "MaxLenT-FP2P_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@DirtiesContext(methodMode = MethodMode.AFTER_METHOD) // restart application after this
	@Order(18)
	void testSF2Fi_KeyLess_Configuration() throws IOException {
//		repo.deleteAll(); //though no need as no db interaction
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null); // though no need as no db interaction

		dto.setProfilesBasedOnkKey(KeyChoice.PROFILES_WITHOUT_KEY);
		dto.setSequencerChoice(SequencerChoice.SLOW);
		dto.setShufflingChoiceInAssembly(ShufflingChoice.FIXED_POSITIONS);

		dto.setVIdCountToGenerate(2000);

		Set<String> vIdSet = sampleService.getVIdInBulk(dto);
		assertThat(vIdSet).isNotNull();
		assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

		CheckUniqueness.saveInFileWithUniqueCheck(vIdSet,
				new String("SF2Fi_KeyLess_Configuration_" + dto.getVIdCountToGenerate() + ".txt"),
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@Order(19)
	void testSF2Fi_2Nd_Call_KeyLess_Configuration() throws IOException {

		// simulate restart of application.
		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);

		SoftAssertions softAssert = new SoftAssertions();

		dto.setProfilesBasedOnkKey(KeyChoice.PROFILES_WITHOUT_KEY);
		dto.setSequencerChoice(SequencerChoice.SLOW);
		dto.setShufflingChoiceInAssembly(ShufflingChoice.FIXED_POSITIONS);

		// dto.setTimerShufflingChoice(ShufflingChoice.RANDOM_PLACE_MAPPINGS);

		dto.setVIdCountToGenerate(2000);

		Set<String> vIdSet;
		for (int i = 0; i < 10; i++) {

			vIdSet = sampleService.getVIdInBulk(dto);
			softAssert.assertThat(vIdSet).isNotNull();
			softAssert.assertThat(vIdSet.size()).isEqualTo(dto.getVIdCountToGenerate());

			CheckUniqueness.saveInFileWithUniqueCheck(vIdSet,
					new String("SF2Fi_KeyLess_Configuration_" + dto.getVIdCountToGenerate() + ".txt"),
					((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
		}
		softAssert.assertAll();

	}

	@Test
	@Order(20)
	void test_SF2P_GetVIdInBulk_In_Controller() throws Exception {

		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);
		repo.deleteAll();

		dto.setSequencerChoice(SequencerChoice.SLOW);
		dto.setVIdCountToGenerate(2000);

		ParameterizedTypeReference<LinkedHashSet<String>> ref = new ParameterizedTypeReference<LinkedHashSet<String>>() {
		};

		ResponseEntity<LinkedHashSet<String>> response = testRestTemplate.exchange("/getVIdInBulk", HttpMethod.POST,
				new HttpEntity<>(dto), ref);
		assertEquals(response.getStatusCode(), HttpStatus.OK);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().size()).isEqualTo(2000);

		CheckUniqueness.saveInFileWithUniqueCheck(response.getBody(), "SF2P_GetVIdInBulk_In_Controller_2000.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

	@Test
	@Order(21)
	void test_SF2P_GetVId_In_Controller() throws Exception {

		((VIdServiceImpl) sampleService).setVId(null);
		((VIdServiceImpl) sampleService).setState(null);
		repo.deleteAll();

		dto.setSequencerChoice(SequencerChoice.SLOW);
		dto.setVIdCountToGenerate(1);

		ResponseEntity<String> response = testRestTemplate.exchange("/getVId", HttpMethod.POST, new HttpEntity<>(dto),
				String.class);
		assertEquals(response.getStatusCode(), HttpStatus.OK);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().length()).isGreaterThanOrEqualTo(3);

		CheckUniqueness.saveInFileWithUniqueCheck(Collections.singleton(response.getBody()),
				"SF2P_GetVId_In_Controller_1.txt",
				((VIdServiceImpl) sampleService).getVId().getTotalNumberOfDbCallsTillNow());
	}

}
