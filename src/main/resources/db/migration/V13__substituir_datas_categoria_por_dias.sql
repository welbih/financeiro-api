ALTER TABLE categorias
    ADD COLUMN dia_vencimento INTEGER CHECK (dia_vencimento BETWEEN 1 AND 31),
    ADD COLUMN dia_previsao_pagamento INTEGER CHECK (dia_previsao_pagamento BETWEEN 1 AND 31);

UPDATE categorias
SET dia_vencimento = EXTRACT(DAY FROM data_vencimento)::INTEGER,
    dia_previsao_pagamento = EXTRACT(DAY FROM data_previsao_pagamento)::INTEGER;

ALTER TABLE categorias
    DROP COLUMN data_vencimento,
    DROP COLUMN data_previsao_pagamento;
