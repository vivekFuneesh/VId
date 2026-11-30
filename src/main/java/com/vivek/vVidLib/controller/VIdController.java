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

package com.vivek.vVidLib.controller;

import java.util.Set;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vivek.vVidLib.models.InitializerDto;
import com.vivek.vVidLib.service.VIdService;

@RestController
@RequestMapping("")
@Validated
public class VIdController {
	@Autowired
	ApplicationContext context;

	@Autowired
	ObjectMapper objectMapper;

	@Autowired
	VIdService sampleVIdService;

	@PostMapping(path = "/getVId")
	public String getVId(@RequestBody @Valid InitializerDto dto) {
		return sampleVIdService.getVId(dto);
	}

	@PostMapping("/getVIdInBulk")
	public Set<String> getVIdInBulk(@RequestBody @Valid InitializerDto dto) {
		return sampleVIdService.getVIdInBulk(dto);
	}
}
