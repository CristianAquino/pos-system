DROP FUNCTION IF EXISTS fn_generate_sale_code();
CREATE SEQUENCE IF NOT EXISTS seq_sale_code;
CREATE OR REPLACE FUNCTION fn_generate_sale_code()
RETURNS TRIGGER
AS $$
DECLARE
    v_tax INTEGER := 0;
    v_code VARCHAR := '';
BEGIN

    BEGIN
        -- Generar código correlativo
        v_code := 'S' || LPAD(NEXTVAL('seq_sale_code')::TEXT, 6, '0');
    END;

    BEGIN
        SELECT rate
        INTO v_tax
        FROM pos_system_tax_rates
        WHERE status = 'A' AND effective_to IS NULL;
    END;

    NEW.sale_code := v_code;
    NEW.ptax := COALESCE(v_tax, 0);

    RETURN NEW;

END;
$$ LANGUAGE plpgsql;