package com.harborline.carelink.common;

import java.util.List;

public record AddressDto(List<String> line, String city, String state, String postalCode, String country) {
}
