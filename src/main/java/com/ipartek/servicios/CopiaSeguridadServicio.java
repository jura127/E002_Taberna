package com.ipartek.servicios;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

public interface CopiaSeguridadServicio {

	ResponseEntity<Resource> generarZipBackup();
	boolean restaurarZipBackup(MultipartFile multipartFile);
}
