package com.ipartek.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tickets")
public class Ticket {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(nullable = false)
	private LocalDate fecha;

	@Column(nullable = false)
	private LocalTime hora;

	@OneToMany(mappedBy = "ticketFK", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	private List<LineaTicket> listaLineas = new ArrayList<>();

	// 1. Total con IVA a pagar del ticket completo
	public BigDecimal getTotalTicket() {
		BigDecimal total = BigDecimal.ZERO;
		if (listaLineas != null) {
			for (LineaTicket lt : listaLineas) {
				total = total.add(lt.getTotalLinea());
			}
		}
		return total.setScale(2, RoundingMode.HALF_UP);
	}

	// 2. Base imponible total (suma de los importes sin IVA de cada línea)
	public BigDecimal getTotalBaseImponible() {
		BigDecimal totalBase = BigDecimal.ZERO;
		if (listaLineas != null) {
			for (LineaTicket lt : listaLineas) {
				totalBase = totalBase.add(lt.getTotalSinIva());
			}
		}
		return totalBase.setScale(2, RoundingMode.HALF_UP);
	}

	// 3. Cuota total de IVA (Total con IVA - Total Base Imponible)
	public BigDecimal getTotalCuotaIva() {
		return getTotalTicket().subtract(getTotalBaseImponible()).setScale(2, RoundingMode.HALF_UP);
	}
}