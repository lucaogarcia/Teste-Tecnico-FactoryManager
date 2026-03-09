CREATE TABLE IF NOT EXISTS materia_prima (
    id UUID PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    nome VARCHAR(255) NOT NULL,
    quantidade_estoque NUMERIC(15, 3) NOT NULL,
    unidade VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS produto (
    id UUID PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    nome VARCHAR(255) NOT NULL,
    valor NUMERIC(15, 2) NOT NULL
);

CREATE TABLE IF NOT EXISTS composicao_produto (
    id UUID PRIMARY KEY,
    produto_id BIGINT NOT NULL REFERENCES produto(id),
    materia_prima_id BIGINT NOT NULL REFERENCES materia_prima(id),
    quantidade_necessaria NUMERIC(15, 3) NOT NULL
);
