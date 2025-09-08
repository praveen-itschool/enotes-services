package com.becoder.util;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import com.becoder.dto.CategoryDto;
import com.becoder.dto.TodoDto;
import com.becoder.dto.TodoDto.StatusDto;
import com.becoder.dto.UserRequest;
import com.becoder.enums.TodoStatus;
import com.becoder.exception.ExistDataException;
import com.becoder.exception.ResourceNotFoundException;
import com.becoder.exception.ValidationException;
import com.becoder.repository.RoleRepository;
import com.becoder.repository.UserRepository;

@Component
public class Validation {

	@Autowired
	private RoleRepository roleRepo;

	@Autowired
	private UserRepository userRepo;

	public void categoryValidation(CategoryDto categoryDto) {

		Map<String, Object> error = new LinkedHashMap<>();

		if (ObjectUtils.isEmpty(categoryDto)) {
			throw new IllegalArgumentException("category Object/JSON shouldn't be null or empty");
		} else {

			// validation name field
			if (ObjectUtils.isEmpty(categoryDto.getName())) {
				error.put("name", "name field is empty or null");
			} else {
				if (categoryDto.getName().length() < 3) {
					error.put("name", "name length min 3");
				}
				if (categoryDto.getName().length() > 100) {
					error.put("name", "name length max 100");
				}
			}

			// validation dscription
			if (ObjectUtils.isEmpty(categoryDto.getDescription())) {
				error.put("description", "description field is empty or null");
			}

			// validation isActive
			if (ObjectUtils.isEmpty(categoryDto.getIsActive())) {
				error.put("isActive", "isActive field is empty or null");
			} else {
				if (categoryDto.getIsActive() != Boolean.TRUE.booleanValue()
						&& categoryDto.getIsActive() != Boolean.FALSE.booleanValue()) {
					error.put("isActive", "invalid value isActive field ");
				}
			}
		}
		if (!error.isEmpty()) {
			throw new ValidationException(error);
		}

	}

	public void todoValidation(TodoDto todo) throws Exception {
		StatusDto reqStatus = todo.getStatus();
		Boolean statusFound = false;
		for (TodoStatus st : TodoStatus.values()) {
			if (st.getId().equals(reqStatus.getId())) {
				statusFound = true;
			}
		}
		if (!statusFound) {
			throw new ResourceNotFoundException("invalid status");
		}
	}
	/*
StringUtils.hasText() चेक करता है कि string:

null नहीं है

खाली ("") नहीं है

सिर्फ spaces (" ") नहीं है

यानि अगर userDto.getFirstName() null, खाली, या सिर्फ spaces है → condition true होगी।

उस स्थिति में exception फेंकी जाएगी:

throw new IllegalArgumentException("first name is invalid");


इसका मतलब है कि अगर user का firstName सही तरीके से भरा नहीं गया तो "first name is invalid" मैसेज के साथ 
IllegalArgumentException फेंका जाएगा।
	 */

	public void userValidation(UserRequest userDto) {

		if (!StringUtils.hasText(userDto.getFirstName())) {
			throw new IllegalArgumentException("first name is invalid");
		}

		if (!StringUtils.hasText(userDto.getLastName())) {
			throw new IllegalArgumentException("last name is invalid");
		}
/*
समझाइश हिंदी में

Email खाली या गलत फ़ॉर्मेट होने पर चेक

if (!StringUtils.hasText(userDto.getEmail()) 
    || !userDto.getEmail().matches(Constants.EMAIL_REGEX))


StringUtils.hasText(userDto.getEmail()) चेक करता है कि ईमेल null, खाली ("") या सिर्फ space नहीं है।

userDto.getEmail().matches(Constants.EMAIL_REGEX) चेक करता है कि ईमेल एक valid format में है (जैसे abc@gmail.com)।

👉 अगर ईमेल खाली है या regex pattern से मैच नहीं करता → तो error फेंका जाएगा:

throw new IllegalArgumentException("email is invalid");


Email पहले से मौजूद है या नहीं, चेक

अगर ईमेल valid है तो else block चलेगा:

Boolean existEmail = userRepo.existsByEmail(userDto.getEmail());


यह डेटाबेस से चेक करता है कि यह ईमेल पहले से मौजूद है या नहीं।

👉 अगर existEmail == true (यानी ईमेल पहले से मौजूद है) → तो यह exception फेंकेगा:

throw new ExistDataException("Email already exist");

आसान भाषा में

➡️ यह कोड यूज़र के ईमेल को validate करता है।

अगर ईमेल खाली है या गलत फॉर्मेट का है → "email is invalid" error देगा।

अगर ईमेल valid है लेकिन पहले से डेटाबेस में मौजूद है → "Email already exist" error देगा। 
 * 
 */
		if (!StringUtils.hasText(userDto.getEmail()) || !userDto.getEmail().matches(Constants.EMAIL_REGEX)) {
			throw new IllegalArgumentException("email is invalid");
		} else {
			// validate email exist
			Boolean existEmail = userRepo.existsByEmail(userDto.getEmail());
			if (existEmail) {
				throw new ExistDataException("Email already exist");
			}
		}

		if (!StringUtils.hasText(userDto.getMobNo()) || !userDto.getMobNo().matches(Constants.MOBNO_REGEX)) {
			throw new IllegalArgumentException("mobno is invalid");
		}

		if (CollectionUtils.isEmpty(userDto.getRoles())) {
			throw new IllegalArgumentException("role is invalid");
		} else {

			List<Integer> roleIds = roleRepo.findAll().stream().map(r -> r.getId()).toList();

			List<Integer> invalidReqRoleids = userDto.getRoles().stream().map(r -> r.getId())
					.filter(roleId -> !roleIds.contains(roleId)).toList();

			if (!CollectionUtils.isEmpty(invalidReqRoleids)) {
				throw new IllegalArgumentException("role is invalid" + invalidReqRoleids);
			}
		}

	}

}
