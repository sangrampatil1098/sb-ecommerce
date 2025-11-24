package com.ecommerce.project.controller;


import com.ecommerce.project.dto.AddressDTO;
import com.ecommerce.project.model.User;
import com.ecommerce.project.security.AuthUtil;
import com.ecommerce.project.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AddressController {

    @Autowired
    AuthUtil authUtil;

    @Autowired
    AddressService addressService;

    @PostMapping("/addresses")
    public ResponseEntity<AddressDTO> createAddress(@RequestBody AddressDTO addressDTO){
        User user = authUtil.loggedInUser();
        return  new ResponseEntity<>(addressService.createUser(addressDTO, user), HttpStatus.OK);
    }

    @GetMapping("/addresses")
    public ResponseEntity< List<AddressDTO>> getAddresses(){
        List<AddressDTO> addressDTOList = addressService.getAddresses();
        return  new ResponseEntity<>(addressDTOList, HttpStatus.OK);
    }

    @GetMapping("/addresses/{addressId}")
    public ResponseEntity<AddressDTO> getAddressById(@PathVariable Long addressId){
            AddressDTO addressDTO = addressService.findAddressById(addressId);
            return  new ResponseEntity<>(addressDTO, HttpStatus.FOUND);
    }

    @GetMapping("addresses/user/adress")
    public ResponseEntity<List<AddressDTO>> getAddressByUser(){
        Long loggedInUserId = authUtil.loggedInUserId();;
        List<AddressDTO> addressDTOList = addressService.getAddressByUser(loggedInUserId);
        return new ResponseEntity<>(addressDTOList, HttpStatus.OK);
    }

    @PutMapping("/addresses/{addressId}")
    public ResponseEntity<AddressDTO> updateAddressById(@PathVariable Long addressId, @RequestBody AddressDTO addressDTO){
        AddressDTO updatedAddressDTO = addressService.updateAddressById(addressId, addressDTO);
        return  new ResponseEntity<>(updatedAddressDTO, HttpStatus.FOUND);
    }

    @DeleteMapping("/addresses/{addressId}")
    public ResponseEntity<String> deleteAddressById(@PathVariable Long addressId){
        String message = addressService.deleteAddressById(addressId);
        return  new ResponseEntity<>(message, HttpStatus.FOUND);
    }
}
