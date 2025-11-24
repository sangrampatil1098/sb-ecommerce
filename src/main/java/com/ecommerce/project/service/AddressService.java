package com.ecommerce.project.service;

import com.ecommerce.project.dto.AddressDTO;
import com.ecommerce.project.model.User;

import java.util.List;

public interface AddressService {
    AddressDTO createUser(AddressDTO addressDTO, User user);

    List<AddressDTO> getAddresses();

    AddressDTO findAddressById(Long addressId);

    List<AddressDTO> getAddressByUser(Long loggedInUserId);

    AddressDTO updateAddressById(Long addressId, AddressDTO addressDTO);

    String deleteAddressById(Long addressId);
}
