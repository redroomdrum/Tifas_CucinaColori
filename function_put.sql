CREATE OR REPLACE FUNCTION put_ordine() RETURNS trigger AS $put_ordine$ 
DECLARE
	num_lotti_mag INTEGER;
	num_lotti_tot INTEGER;
	num_pres INTEGER;
 BEGIN 
 -- Aggiorna la tabella delle barche non più in uso 
 SELECT numero_lotti into num_pres FROM prodotti_magazzino WHERE lotto = new.lotto and codice_prodotto = new.id_prodotto and peso_lotto = new.peso_lotto;
 IF num_pres = 1 
 THEN DELETE FROM  prodotti_magazzino WHERE codice_prodotto =  new.id_prodotto AND
   lotto = new.lotto AND peso_lotto = new.peso_lotto; 
 ELSE
 SELECT numero_lotti INTO num_lotti_mag FROM prodotti_magazzino WHERE lotto = new.lotto and codice_prodotto = new.id_prodotto  and peso_lotto = new.peso_lotto;
 num_lotti_tot = num_lotti_mag - 1;
 UPDATE prodotti_magazzino SET numero_lotti = num_lotti_tot WHERE lotto = new.lotto and codice_prodotto = new.id_prodotto  and peso_lotto = new.peso_lotto;
 END if;
 RETURN OLD; 
 END 
$put_ordine$ LANGUAGE plpgsql; 