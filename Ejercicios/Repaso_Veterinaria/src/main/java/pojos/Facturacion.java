package pojos;

import java.time.LocalDateTime;
import java.util.Objects;

public class Facturacion {

	private Integer idFactura;
	private Integer idCita;
	private LocalDateTime fechaEmision;
	private Integer importeTotal;
	private String estadoPago;

	public Facturacion() {
	}

	public Facturacion(Integer idFactura, Integer idCita, LocalDateTime fechaEmision,
			Integer importeTotal, String estadoPago) {
		this.idFactura = idFactura;
		this.idCita = idCita;
		this.fechaEmision = fechaEmision;
		this.importeTotal = importeTotal;
		this.estadoPago = estadoPago;
	}

	public Integer getIdFactura() {
		return idFactura;
	}

	public void setIdFactura(Integer idFactura) {
		this.idFactura = idFactura;
	}

	public Integer getIdCita() {
		return idCita;
	}

	public void setIdCita(Integer idCita) {
		this.idCita = idCita;
	}

	public LocalDateTime getFechaEmision() {
		return fechaEmision;
	}

	public void setFechaEmision(LocalDateTime fechaEmision) {
		this.fechaEmision = fechaEmision;
	}

	public Integer getImporteTotal() {
		return importeTotal;
	}

	public void setImporteTotal(Integer importeTotal) {
		this.importeTotal = importeTotal;
	}

	public String getEstadoPago() {
		return estadoPago;
	}

	public void setEstadoPago(String estadoPago) {
		this.estadoPago = estadoPago;
	}

	@Override
	public int hashCode() {
		return Objects.hash(idFactura);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null || getClass() != obj.getClass()) {
			return false;
		}
		Facturacion other = (Facturacion) obj;
		return Objects.equals(idFactura, other.idFactura);
	}

	@Override
	public String toString() {
		return "Facturacion [idFactura=" + idFactura + ", idCita=" + idCita + ", fechaEmision="
				+ fechaEmision + ", importeTotal=" + importeTotal + ", estadoPago=" + estadoPago
				+ "]";
	}
}