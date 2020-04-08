package export_prodotti.beans;

import java.time.LocalDate;
import java.util.Objects;

public class ArriviFattureDDTMapKey
{
	private String codiceFornitore = "";
	private LocalDate dataDDT = null;
	private String numeroDDT = "";
	
	public String getCodiceFornitore()
	{
		return codiceFornitore;
	}
	
	public void setCodiceFornitore(String codiceFornitore)
	{
		this.codiceFornitore = codiceFornitore;
	}
	
	public LocalDate getDataDDT()
	{
		return dataDDT;
	}
	
	public void setDataDDT(LocalDate dataDDT)
	{
		this.dataDDT = dataDDT;
	}
	
	public String getNumeroDDT()
	{
		return numeroDDT;
	}
	
	public void setNumeroDDT(String numeroDDT)
	{
		this.numeroDDT = numeroDDT;
	}
	
	@Override
	public boolean equals(Object o)
	{
		if (this == o) return true;
		if (!(o instanceof ArriviFattureDDTMapKey)) return false;
		ArriviFattureDDTMapKey that = (ArriviFattureDDTMapKey) o;
		return codiceFornitore.equals(that.codiceFornitore) &&
				dataDDT.equals(that.dataDDT) &&
				numeroDDT.equals(that.numeroDDT);
	}
	
	@Override
	public int hashCode()
	{
		return Objects.hash(codiceFornitore, dataDDT, numeroDDT);
	}
}
