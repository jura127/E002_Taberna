package com.ipartek.servicios.imp;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.multipart.MultipartFile;

import com.ipartek.modelo.Alergeno;
import com.ipartek.modelo.Categoria;
import com.ipartek.modelo.Iva;
import com.ipartek.modelo.LineaTicket;
import com.ipartek.modelo.Producto;
import com.ipartek.modelo.Ticket;
import com.ipartek.repositorio.AlergenoRepositorio;
import com.ipartek.repositorio.CategoriaRepositorio;
import com.ipartek.repositorio.IvaRepositorio;
import com.ipartek.repositorio.LineaTicketRepositorio;
import com.ipartek.repositorio.ProductoRepositorio;
import com.ipartek.repositorio.TicketRepositorio;
import com.ipartek.servicios.CopiaSeguridadServicio;

@Service
public class CopiaSeguridadServicioImp implements CopiaSeguridadServicio {

	@Autowired
	private IvaRepositorio ivaRepo;
	@Autowired
	private CategoriaRepositorio categoriaRepo;
	@Autowired
	private AlergenoRepositorio alergenoRepo;
	@Autowired
	private ProductoRepositorio productoRepo;
	@Autowired
	private TicketRepositorio ticketRepo;
	@Autowired
	private LineaTicketRepositorio lineaTicketRepo;

	@PersistenceContext
	private EntityManager entityManager;

	@Value("${ruta.fotos}")
	private String carpetaUploads;

	private File getDirectorioUploads() {
		String rutaLimpia = carpetaUploads.replace("\"", "").trim();
		File uploadDir = new File(System.getProperty("user.dir"), rutaLimpia);
		if (!uploadDir.exists()) {
			uploadDir.mkdirs();
		}
		return uploadDir;
	}

	@Override
	public ResponseEntity<Resource> generarZipBackup() {
		File tempDir = null;
		try {
			tempDir = Files.createTempDirectory("backup_taberna_").toFile();

			// 1. Exportar IVAS
			File fIva = new File(tempDir, "ivas.csv");
			try (FileWriter writer = new FileWriter(fIva)) {
				for (Iva i : ivaRepo.findAll()) {
					writer.write(i.getId() + "," + i.getPorcentaje() + "\n");
				}
			}

			// 2. Exportar CATEGORIAS
			File fCat = new File(tempDir, "categorias.csv");
			try (FileWriter writer = new FileWriter(fCat)) {
				for (Categoria c : categoriaRepo.findAll()) {
					writer.write(c.getId() + "," + escapeCsv(c.getNombre()) + "\n");
				}
			}

			// 3. Exportar ALERGENOS
			File fAle = new File(tempDir, "alergenos.csv");
			try (FileWriter writer = new FileWriter(fAle)) {
				for (Alergeno a : alergenoRepo.findAll()) {
					writer.write(a.getId() + "," + escapeCsv(a.getNombre()) + "\n");
				}
			}

			// 4. Exportar PRODUCTOS
			File fProd = new File(tempDir, "productos.csv");
			try (FileWriter writer = new FileWriter(fProd)) {
				for (Producto p : productoRepo.findAll()) {
					Object catId = (p.getCategoriaFK() != null) ? p.getCategoriaFK().getId() : "";
					Object ivaId = (p.getIvaFK() != null) ? p.getIvaFK().getId() : "";
					writer.write(p.getId() + "," + escapeCsv(p.getNombre()) + "," + p.getPrecio() + "," + catId + ","
							+ ivaId + "," + escapeCsv(p.getFoto()) + "\n");
				}
			}

			// 5. Exportar IMAGEN.CSV
			File fImgCsv = new File(tempDir, "imagen.csv");
			try (FileWriter writer = new FileWriter(fImgCsv)) {
				for (Producto p : productoRepo.findAll()) {
					if (p.getFoto() != null && !p.getFoto().trim().isEmpty()) {
						writer.write(p.getId() + "," + escapeCsv(p.getFoto()) + "\n");
					}
				}
			}

			// 6. Exportar PRODUCTOS_ALERGENOS
			File fProdAle = new File(tempDir, "productos_alergenos.csv");
			try (FileWriter writer = new FileWriter(fProdAle)) {
				for (Producto p : productoRepo.findAll()) {
					if (p.getListaAlergenos() != null) {
						for (Alergeno a : p.getListaAlergenos()) {
							writer.write(p.getId() + "," + a.getId() + "\n");
						}
					}
				}
			}

			// 7. Exportar TICKETS
			File fTic = new File(tempDir, "tickets.csv");
			try (FileWriter writer = new FileWriter(fTic)) {
				for (Ticket t : ticketRepo.findAll()) {
					writer.write(t.getId() + "," + t.getFecha() + "," + t.getHora() + "\n");
				}
			}

			// 8. Exportar LINEAS_TICKETS
			File fLin = new File(tempDir, "lineas_tickets.csv");
			try (FileWriter writer = new FileWriter(fLin)) {
				for (LineaTicket l : lineaTicketRepo.findAll()) {
					Object prodId = (l.getProductoFK() != null) ? l.getProductoFK().getId() : "";
					Object ticketId = (l.getTicketFK() != null) ? l.getTicketFK().getId() : "";
					writer.write(l.getId() + "," + l.getCantidad() + "," + prodId + "," + ticketId + "\n");
				}
			}

			// 9. CREAR CARPETA 'img' EN EL TEMPORAL Y GUARDAR LAS IMÁGENES DENTRO
			File uploadServerDir = getDirectorioUploads(); 
			File targetRuntimeDir = new File(System.getProperty("user.dir"), "target/classes/static/img");
			File zipImgDir = new File(tempDir, "img");
			zipImgDir.mkdirs();

			for (Producto p : productoRepo.findAll()) {
				if (p.getFoto() != null && !p.getFoto().trim().isEmpty()) {
					String nombreFotoDb = p.getFoto().trim();
					File imgFile = null;

					File f1 = new File(uploadServerDir, nombreFotoDb);
					if (f1.exists() && f1.isFile()) {
						imgFile = f1;
					} else if (uploadServerDir.exists() && uploadServerDir.isDirectory()) {
						File[] ficheros = uploadServerDir.listFiles();
						if (ficheros != null) {
							for (File f : ficheros) {
								if (f.getName().equalsIgnoreCase(nombreFotoDb)) {
									imgFile = f;
									break;
								}
							}
						}
					}

					if ((imgFile == null || !imgFile.exists()) && targetRuntimeDir.exists() && targetRuntimeDir.isDirectory()) {
						File f2 = new File(targetRuntimeDir, nombreFotoDb);
						if (f2.exists() && f2.isFile()) {
							imgFile = f2;
						} else {
							File[] ficherosTarget = targetRuntimeDir.listFiles();
							if (ficherosTarget != null) {
								for (File f : ficherosTarget) {
									if (f.getName().equalsIgnoreCase(nombreFotoDb)) {
										imgFile = f;
										break;
									}
								}
							}
						}
					}

					if (imgFile != null && imgFile.exists() && imgFile.isFile()) {
						File destFile = new File(zipImgDir, imgFile.getName());
						Files.copy(imgFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
					}
				}
			}

			String formatoFecha = java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm"));
			String nombreZip = formatoFecha + "_backup.zip";
			File zipFile = new File(tempDir.getParent(), nombreZip);

			try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))) {
				File[] archivosParaZip = tempDir.listFiles();
				if (archivosParaZip != null) {
					for (File archivo : archivosParaZip) {
						agregarArchivoAlZip(archivo, archivo.getName(), zos);
					}
				}
			}

			byte[] bytes = Files.readAllBytes(zipFile.toPath());
			ByteArrayResource resource = new ByteArrayResource(bytes);
			Files.deleteIfExists(zipFile.toPath());

			return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
					.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombreZip + "\"")
					.body(resource);

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.internalServerError().build();
		}
	}

	private void agregarArchivoAlZip(File archivo, String nombreRelativo, ZipOutputStream zos) throws Exception {
		if (archivo.isDirectory()) {
			File[] hijos = archivo.listFiles();
			if (hijos != null) {
				for (File hijo : hijos) {
					String subNombre = nombreRelativo.isEmpty() ? hijo.getName() : nombreRelativo + "/" + hijo.getName();
					agregarArchivoAlZip(hijo, subNombre, zos);
				}
			}
		} else {
			zos.putNextEntry(new ZipEntry(nombreRelativo));
			Files.copy(archivo.toPath(), zos);
			zos.closeEntry();
		}
	}

	@Override
	@Transactional
	public boolean restaurarZipBackup(MultipartFile multipartFile) {
		File tempZip = null;
		File tempDir = null;
		try {
			tempZip = File.createTempFile("upload_", ".zip");
			multipartFile.transferTo(tempZip);

			tempDir = Files.createTempDirectory("restore_").toFile();

			try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(tempZip.toPath()))) {
				ZipEntry entry;
				while ((entry = zis.getNextEntry()) != null) {
					File newFile = new File(tempDir, entry.getName());
					if (entry.isDirectory()) {
						newFile.mkdirs();
					} else {
						newFile.getParentFile().mkdirs();
						Files.copy(zis, newFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
					}
					zis.closeEntry();
				}
			}

			// 1. VACIAR BASE DE DATOS
			entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 0;").executeUpdate();
			entityManager.createNativeQuery("DELETE FROM lineas_tickets;").executeUpdate();
			entityManager.createNativeQuery("DELETE FROM tickets;").executeUpdate();
			entityManager.createNativeQuery("DELETE FROM productos_alergenos;").executeUpdate();
			entityManager.createNativeQuery("DELETE FROM productos;").executeUpdate();
			entityManager.createNativeQuery("DELETE FROM alergenos;").executeUpdate();
			entityManager.createNativeQuery("DELETE FROM categorias;").executeUpdate();
			entityManager.createNativeQuery("DELETE FROM ivas;").executeUpdate();
			entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 1;").executeUpdate();

			entityManager.flush();
			entityManager.clear();

			// 2. REINSERCIÓN DE DATOS
			File fIva = new File(tempDir, "ivas.csv");
			if (fIva.exists()) {
				try (BufferedReader br = new BufferedReader(new FileReader(fIva))) {
					String linea;
					while ((linea = br.readLine()) != null) {
						if (linea.trim().isEmpty()) continue;
						String[] v = linea.split(",", -1);
						Integer id = parseInteger(v[0]);
						BigDecimal porcentaje = parseBigDecimal(v.length > 1 ? v[1] : null);
						if (id != null) {
							entityManager.createNativeQuery("INSERT INTO ivas (id, porcentaje) VALUES (?, ?)")
									.setParameter(1, id).setParameter(2, porcentaje).executeUpdate();
						}
					}
				}
			}

			File fCat = new File(tempDir, "categorias.csv");
			if (fCat.exists()) {
				try (BufferedReader br = new BufferedReader(new FileReader(fCat))) {
					String linea;
					while ((linea = br.readLine()) != null) {
						if (linea.trim().isEmpty()) continue;
						String[] v = linea.split(",", -1);
						Integer id = parseInteger(v[0]);
						String nombre = (v.length > 1) ? v[1].trim() : "";
						if (id != null) {
							entityManager.createNativeQuery("INSERT INTO categorias (id, nombre) VALUES (?, ?)")
									.setParameter(1, id).setParameter(2, nombre).executeUpdate();
						}
					}
				}
			}

			File fAle = new File(tempDir, "alergenos.csv");
			if (fAle.exists()) {
				try (BufferedReader br = new BufferedReader(new FileReader(fAle))) {
					String linea;
					while ((linea = br.readLine()) != null) {
						if (linea.trim().isEmpty()) continue;
						String[] v = linea.split(",", -1);
						Integer id = parseInteger(v[0]);
						String nombre = (v.length > 1) ? v[1].trim() : "";
						if (id != null) {
							entityManager.createNativeQuery("INSERT INTO alergenos (id, nombre) VALUES (?, ?)")
									.setParameter(1, id).setParameter(2, nombre).executeUpdate();
						}
					}
				}
			}

			File fProd = new File(tempDir, "productos.csv");
			if (fProd.exists()) {
				try (BufferedReader br = new BufferedReader(new FileReader(fProd))) {
					String linea;
					while ((linea = br.readLine()) != null) {
						if (linea.trim().isEmpty()) continue;
						String[] v = linea.split(",", -1);
						Integer id = parseInteger(v[0]);
						if (id != null) {
							String nombre = v.length > 1 ? v[1].trim() : "";
							BigDecimal precio = parseBigDecimal(v.length > 2 ? v[2] : null);
							Integer catId = parseInteger(v.length > 3 ? v[3] : null);
							Integer ivaId = parseInteger(v.length > 4 ? v[4] : null);
							String foto = v.length > 5 ? v[5].trim() : "";
							entityManager.createNativeQuery(
									"INSERT INTO productos (id, nombre, precio, categoria_fk, iva_fk, foto) VALUES (?, ?, ?, ?, ?, ?)")
									.setParameter(1, id).setParameter(2, nombre).setParameter(3, precio)
									.setParameter(4, catId).setParameter(5, ivaId).setParameter(6, foto)
									.executeUpdate();
						}
					}
				}
			}

			// 3. REFORZAR CON EL IMAGEN.CSV
			File fImgCsv = new File(tempDir, "imagen.csv");
			if (fImgCsv.exists()) {
				try (BufferedReader br = new BufferedReader(new FileReader(fImgCsv))) {
					String linea;
					while ((linea = br.readLine()) != null) {
						if (linea.trim().isEmpty()) continue;
						String[] v = linea.split(",", -1);
						Integer prodId = parseInteger(v[0]);
						String foto = v.length > 1 ? v[1].trim() : "";
						if (prodId != null && !foto.isEmpty()) {
							entityManager.createNativeQuery("UPDATE productos SET foto = ? WHERE id = ?")
									.setParameter(1, foto).setParameter(2, prodId).executeUpdate();
						}
					}
				}
			}

			File fProdAle = new File(tempDir, "productos_alergenos.csv");
			if (fProdAle.exists()) {
				try (BufferedReader br = new BufferedReader(new FileReader(fProdAle))) {
					String linea;
					while ((linea = br.readLine()) != null) {
						if (linea.trim().isEmpty()) continue;
						String[] v = linea.split(",", -1);
						Integer prodId = parseInteger(v[0]);
						Integer aleId = parseInteger(v.length > 1 ? v[1] : null);
						if (prodId != null && aleId != null) {
							entityManager
									.createNativeQuery(
											"INSERT INTO productos_alergenos (producto_id, alergeno_id) VALUES (?, ?)")
									.setParameter(1, prodId).setParameter(2, aleId).executeUpdate();
						}
					}
				}
			}

			File fTic = new File(tempDir, "tickets.csv");
			if (fTic.exists()) {
				try (BufferedReader br = new BufferedReader(new FileReader(fTic))) {
					String linea;
					while ((linea = br.readLine()) != null) {
						if (linea.trim().isEmpty()) continue;
						String[] v = linea.split(",", -1);
						Integer id = parseInteger(v[0]);
						if (id != null) {
							LocalDate fecha = parseLocalDate(v.length > 1 ? v[1] : null);
							LocalTime hora = parseLocalTime(v.length > 2 ? v[2] : null);
							entityManager.createNativeQuery("INSERT INTO tickets (id, fecha, hora) VALUES (?, ?, ?)")
									.setParameter(1, id).setParameter(2, fecha).setParameter(3, hora).executeUpdate();
						}
					}
				}
			}

			File fLin = new File(tempDir, "lineas_tickets.csv");
			if (fLin.exists()) {
				try (BufferedReader br = new BufferedReader(new FileReader(fLin))) {
					String linea;
					while ((linea = br.readLine()) != null) {
						if (linea.trim().isEmpty()) continue;
						String[] v = linea.split(",", -1);
						Integer id = parseInteger(v[0]);
						if (id != null) {
							Integer cantidad = parseInteger(v.length > 1 ? v[1] : null) != null ? parseInteger(v[1]) : 1;
							Integer prodId = parseInteger(v.length > 2 ? v[2] : null);
							Integer ticketId = parseInteger(v.length > 3 ? v[3] : null);
							entityManager.createNativeQuery(
									"INSERT INTO lineas_tickets (id, cantidad, producto_fk, ticket_fk) VALUES (?, ?, ?, ?)")
									.setParameter(1, id).setParameter(2, cantidad).setParameter(3, prodId)
									.setParameter(4, ticketId).executeUpdate();
						}
					}
				}
			}

			// 4. RESTAURACIÓN DE IMÁGENES RECURSIVA GUIADA POR IMAGEN.CSV
			File targetUploadsDir = getDirectorioUploads();
			File targetRuntimeDir = new File(System.getProperty("user.dir"), "target/classes/static/img");
			
			if (fImgCsv.exists()) {
				try (BufferedReader br = new BufferedReader(new FileReader(fImgCsv))) {
					String linea;
					while ((linea = br.readLine()) != null) {
						if (linea.trim().isEmpty()) continue;
						String[] v = linea.split(",", -1);
						if (v.length > 1) {
							String nombreFoto = v[1].trim();
							if (!nombreFoto.isEmpty()) {
								File archivoImagenEnTemp = buscarArchivoEnDirectorio(tempDir, nombreFoto);

								if (archivoImagenEnTemp != null && archivoImagenEnTemp.exists() && archivoImagenEnTemp.isFile()) {
									try {
										if (!targetUploadsDir.exists()) {
											targetUploadsDir.mkdirs();
										}
										File destImgSrc = new File(targetUploadsDir, archivoImagenEnTemp.getName());
										Files.copy(archivoImagenEnTemp.toPath(), destImgSrc.toPath(), StandardCopyOption.REPLACE_EXISTING);

										if (!targetRuntimeDir.exists()) {
											targetRuntimeDir.mkdirs();
										}
										File destImgRuntime = new File(targetRuntimeDir, archivoImagenEnTemp.getName());
										Files.copy(archivoImagenEnTemp.toPath(), destImgRuntime.toPath(), StandardCopyOption.REPLACE_EXISTING);
									} catch (Exception imgEx) {
										imgEx.printStackTrace();
									}
								}
							}
						}
					}
				}
			}

			return true;
		} catch (Exception e) {
			e.printStackTrace();
			TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
			try {
				entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 1;").executeUpdate();
			} catch (Exception ignored) {
			}
			return false;
		} finally {
			try {
				if (tempZip != null && tempZip.exists())
					Files.deleteIfExists(tempZip.toPath());
				if (tempDir != null && tempDir.exists()) {
					Files.walk(tempDir.toPath()).sorted((a, b) -> b.compareTo(a)).forEach(path -> {
						try {
							Files.delete(path);
						} catch (Exception ignored) {
						}
					});
				}
			} catch (Exception ignored) {
			}
		}
	}

	private File buscarArchivoEnDirectorio(File directorio, String nombreBuscado) {
		if (directorio == null || !directorio.exists()) return null;
		File[] ficheros = directorio.listFiles();
		if (ficheros != null) {
			for (File f : ficheros) {
				if (f.isDirectory()) {
					File encontrado = buscarArchivoEnDirectorio(f, nombreBuscado);
					if (encontrado != null) return encontrado;
				} else if (f.getName().equalsIgnoreCase(nombreBuscado)) {
					return f;
				}
			}
		}
		return null;
	}

	private Integer parseInteger(String val) {
		if (val == null || val.trim().isEmpty() || val.equalsIgnoreCase("null")) return null;
		try { return Integer.parseInt(val.trim()); } catch (Exception e) { return null; }
	}

	private BigDecimal parseBigDecimal(String val) {
		if (val == null || val.trim().isEmpty() || val.equalsIgnoreCase("null")) return BigDecimal.ZERO;
		try { return new BigDecimal(val.trim()); } catch (Exception e) { return BigDecimal.ZERO.setScale(2); }
	}

	private LocalDate parseLocalDate(String val) {
		if (val == null || val.trim().isEmpty() || val.equalsIgnoreCase("null")) return null;
		try { return LocalDate.parse(val.trim()); } catch (Exception e) { return null; }
	}

	private LocalTime parseLocalTime(String val) {
		if (val == null || val.trim().isEmpty() || val.equalsIgnoreCase("null")) return null;
		try { return LocalTime.parse(val.trim()); } catch (Exception e) { return null; }
	}

	private String escapeCsv(String val) {
		if (val == null) return "";
		return val.replace(",", " ");
	}
}