CREATE OR REPLACE FUNCTION add_ordine() RETURNS trigger AS $add_ordine$ 
DECLARE
	num_lotti_mag INTEGER;
	num_lotti_tot INTEGER;
	num_pres INTEGER;
 BEGIN 
 -- Aggiorna la tabella delle barche non più in uso 
 SELECT count(*) into num_pres FROM prodotti_magazzino WHERE lotto = new.lotto and codice_prodotto = new.codice_prodotto and peso_lotto = new.peso_lotto;
 IF num_pres = 0 
 THEN INSERT INTO prodotti_magazzino SELECT new.codice_prodotto, new.lotto, new.numero_lotti, new.peso_lotto; 
 ELSE
 SELECT numero_lotti INTO num_lotti_mag FROM prodotti_magazzino WHERE lotto = new.lotto and codice_prodotto = new.codice_prodotto  and peso_lotto = new.peso_lotto;
 num_lotti_tot = num_lotti_mag + new.numero_lotti;
 UPDATE prodotti_magazzino SET numero_lotti = num_lotti_tot WHERE lotto = new.lotto and codice_prodotto = new.codice_prodotto  and peso_lotto = new.peso_lotto;
 END if;
 RETURN OLD; 
 END 
$add_ordine$ LANGUAGE plpgsql; 