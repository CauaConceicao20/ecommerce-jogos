DROP VIEW IF EXISTS public.vw_jogos_mais_vendidos;
DROP VIEW IF EXISTS public.vw_clientes_mais_compraram;
DROP VIEW IF EXISTS public.vw_arrecadacao_categoria;
DROP VIEW IF EXISTS public.vw_pedidos_por_status;
DROP VIEW IF EXISTS public.vw_itens_pedido;
DROP TABLE IF EXISTS public.cart_items;
DROP TABLE IF EXISTS public.carts;
DROP TABLE IF EXISTS public.order_items;
DROP TABLE IF EXISTS public.orders;
DROP TABLE IF EXISTS public.games;
DROP TABLE IF EXISTS public.categories;
DROP TABLE IF EXISTS public.users;
DROP TABLE IF EXISTS public.status;
DROP TABLE IF EXISTS public.roles;

CREATE TABLE IF NOT EXISTS public.roles (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(12) UNIQUE NOT NULL,
    description VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(40) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    role_id BIGINT NOT NULL,
    CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES public.roles(id)
);

CREATE TABLE IF NOT EXISTS public.categories (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(20) UNIQUE NOT NULL,
    description VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.games (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(30) NOT NULL,
    description VARCHAR(100) NOT NULL,
    price DECIMAL(7, 2) NOT NULL,
    stock INTEGER NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    category_id BIGINT NOT NULL,
    CONSTRAINT fk_game_category FOREIGN KEY (category_id) REFERENCES public.categories(id)
);

CREATE TABLE IF NOT EXISTS public.status (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(15) UNIQUE NOT NULL,
    description VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.orders (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    quantity INTEGER NOT NULL,
    total DECIMAL(8, 2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    user_id BIGINT NOT NULL,
    status_id BIGINT NOT NULL,
    CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES public.users(id),
    CONSTRAINT fk_order_status FOREIGN KEY (status_id) REFERENCES public.status(id)
);

CREATE TABLE IF NOT EXISTS public.order_items (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    quantity INTEGER NOT NULL,
    price DECIMAL(7, 2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    order_id BIGINT NOT NULL,
    game_id BIGINT NOT NULL,
    CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES public.orders(id),
    CONSTRAINT fk_order_item_game FOREIGN KEY (game_id) REFERENCES public.games(id)
);

CREATE TABLE IF NOT EXISTS public.carts (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    user_id BIGINT UNIQUE NOT NULL,
    subtotal DECIMAL(8, 2) NOT NULL DEFAULT 0,
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id)
    REFERENCES public.users(id)
);

CREATE TABLE IF NOT EXISTS public.cart_items (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    quantity INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    cart_id BIGINT NOT NULL,
    game_id BIGINT NOT NULL,
    CONSTRAINT fk_cart_item_cart
    FOREIGN KEY (cart_id) REFERENCES public.carts(id),
    CONSTRAINT fk_cart_item_game
    FOREIGN KEY (game_id) REFERENCES public.games(id),
    CONSTRAINT uq_cart_game UNIQUE (cart_id, game_id)
);

INSERT INTO public.roles (name, description) VALUES ('ADMIN', 'Administrador do sistema');

INSERT INTO public.users (name, email, password, phone, role_id)
SELECT 'Admin', 'admin@admin.com', 'admin123', '00000000000', id
FROM public.roles WHERE name = 'ADMIN';

INSERT INTO public.carts (user_id)
SELECT id FROM public.users WHERE email = 'admin@admin.com';

INSERT INTO public.categories (name, description) VALUES
    ('Ação', 'Jogos de ação e combate'),
    ('Aventura', 'Jogos de exploração e aventura'),
    ('RPG', 'Jogos de interpretação de papéis'),
    ('Esporte', 'Jogos esportivos'),
    ('Estratégia', 'Jogos de estratégia e planejamento');

INSERT INTO public.games (name, description, price, stock, category_id) VALUES
    ('God of War',          'Aventura mitológica nórdica',         199.90, 10, (SELECT id FROM public.categories WHERE name = 'Ação')),
    ('Dark Souls III',      'RPG de ação desafiador',              149.90,  8, (SELECT id FROM public.categories WHERE name = 'RPG')),
    ('FIFA 25',             'Simulador de futebol',                299.90, 15, (SELECT id FROM public.categories WHERE name = 'Esporte')),
    ('The Witcher 3',       'RPG de mundo aberto',                 99.90,  5, (SELECT id FROM public.categories WHERE name = 'RPG')),
    ('Minecraft',           'Construção e sobrevivência',          79.90, 20, (SELECT id FROM public.categories WHERE name = 'Aventura')),
    ('Age of Empires IV',   'Estratégia em tempo real',            149.90,  7, (SELECT id FROM public.categories WHERE name = 'Estratégia')),
    ('Sekiro',              'Ação samurai desafiadora',            179.90,  3, (SELECT id FROM public.categories WHERE name = 'Ação')),
    ('Hollow Knight',       'Aventura subterrânea indie',          49.90, 12, (SELECT id FROM public.categories WHERE name = 'Aventura')),
    ('Civilization VI',     'Estratégia de construção de império', 129.90,  6, (SELECT id FROM public.categories WHERE name = 'Estratégia')),
    ('NBA 2K25',            'Simulador de basquete',               249.90,  9, (SELECT id FROM public.categories WHERE name = 'Esporte'));

INSERT INTO public.status (name, description) VALUES
    ('PENDENTE',    'Pedido aguardando pagamento'),
    ('PAGO',        'Pagamento confirmado'),
    ('ENVIADO',     'Pedido enviado ao cliente'),
    ('CANCELADO',   'Pedido cancelado');

INSERT INTO public.roles (name, description) VALUES ('USER', 'Usuário comum');

INSERT INTO public.users (name, email, password, phone, role_id) VALUES
    ('João Silva',  'joao@email.com',  'joao123',  '11999990001', (SELECT id FROM public.roles WHERE name = 'USER')),
    ('Maria Souza', 'maria@email.com', 'maria123', '11999990002', (SELECT id FROM public.roles WHERE name = 'USER'));

INSERT INTO public.carts (user_id)
SELECT id FROM public.users WHERE email IN ('joao@email.com', 'maria@email.com');

-- Pedidos de João (3 pedidos: 2 PAGO, 1 ENVIADO)
INSERT INTO public.orders (quantity, total, user_id, status_id) VALUES
    (2, 349.80, (SELECT id FROM public.users WHERE email = 'joao@email.com'),  (SELECT id FROM public.status WHERE name = 'PAGO')),
    (1, 199.90, (SELECT id FROM public.users WHERE email = 'joao@email.com'),  (SELECT id FROM public.status WHERE name = 'ENVIADO')),
    (2, 229.80, (SELECT id FROM public.users WHERE email = 'joao@email.com'),  (SELECT id FROM public.status WHERE name = 'PAGO'));

-- Pedidos de Maria (2 pedidos: 1 PAGO, 1 CANCELADO)
INSERT INTO public.orders (quantity, total, user_id, status_id) VALUES
    (2, 449.80, (SELECT id FROM public.users WHERE email = 'maria@email.com'), (SELECT id FROM public.status WHERE name = 'PAGO')),
    (1, 149.90, (SELECT id FROM public.users WHERE email = 'maria@email.com'), (SELECT id FROM public.status WHERE name = 'CANCELADO'));

-- Itens pedido 1 de João - God of War x1 + Minecraft x1
INSERT INTO public.order_items (quantity, price, order_id, game_id) VALUES
    (1, 199.90, (SELECT id FROM public.orders WHERE user_id = (SELECT id FROM public.users WHERE email = 'joao@email.com') ORDER BY id LIMIT 1 OFFSET 0), (SELECT id FROM public.games WHERE name = 'God of War')),
    (1,  79.90, (SELECT id FROM public.orders WHERE user_id = (SELECT id FROM public.users WHERE email = 'joao@email.com') ORDER BY id LIMIT 1 OFFSET 0), (SELECT id FROM public.games WHERE name = 'Minecraft'));

-- Itens pedido 2 de João - God of War x1
INSERT INTO public.order_items (quantity, price, order_id, game_id) VALUES
    (1, 199.90, (SELECT id FROM public.orders WHERE user_id = (SELECT id FROM public.users WHERE email = 'joao@email.com') ORDER BY id LIMIT 1 OFFSET 1), (SELECT id FROM public.games WHERE name = 'God of War'));

-- Itens pedido 3 de João - Hollow Knight x1 + Sekiro x1
INSERT INTO public.order_items (quantity, price, order_id, game_id) VALUES
    (1,  49.90, (SELECT id FROM public.orders WHERE user_id = (SELECT id FROM public.users WHERE email = 'joao@email.com') ORDER BY id LIMIT 1 OFFSET 2), (SELECT id FROM public.games WHERE name = 'Hollow Knight')),
    (1, 179.90, (SELECT id FROM public.orders WHERE user_id = (SELECT id FROM public.users WHERE email = 'joao@email.com') ORDER BY id LIMIT 1 OFFSET 2), (SELECT id FROM public.games WHERE name = 'Sekiro'));

-- Itens pedido 1 de Maria - FIFA 25 x1 + NBA 2K25 x1
INSERT INTO public.order_items (quantity, price, order_id, game_id) VALUES
    (1, 299.90, (SELECT id FROM public.orders WHERE user_id = (SELECT id FROM public.users WHERE email = 'maria@email.com') ORDER BY id LIMIT 1 OFFSET 0), (SELECT id FROM public.games WHERE name = 'FIFA 25')),
    (1, 249.90, (SELECT id FROM public.orders WHERE user_id = (SELECT id FROM public.users WHERE email = 'maria@email.com') ORDER BY id LIMIT 1 OFFSET 0), (SELECT id FROM public.games WHERE name = 'NBA 2K25'));

-- Itens pedido 2 de Maria - Dark Souls III x1 (CANCELADO, não aparece nos relatórios)
INSERT INTO public.order_items (quantity, price, order_id, game_id) VALUES
    (1, 149.90, (SELECT id FROM public.orders WHERE user_id = (SELECT id FROM public.users WHERE email = 'maria@email.com') ORDER BY id LIMIT 1 OFFSET 1), (SELECT id FROM public.games WHERE name = 'Dark Souls III'));

CREATE OR REPLACE FUNCTION public.reduzir_estoque(p_game_id BIGINT, p_quantidade INT)
RETURNS VOID
LANGUAGE plpgsql
AS $$
BEGIN
    UPDATE public.games SET stock = stock - p_quantidade, updated_at = NOW()
    WHERE id = p_game_id AND stock >= p_quantidade;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Estoque insuficiente para o jogo %.', p_game_id;
    END IF;
END;
$$;

CREATE OR REPLACE PROCEDURE public.finalizar_pedido(p_order_id BIGINT)
LANGUAGE plpgsql
AS $$
DECLARE
    v_item RECORD;
BEGIN
    FOR v_item IN
        SELECT game_id, quantity FROM public.order_items WHERE order_id = p_order_id
    LOOP
        PERFORM public.reduzir_estoque(v_item.game_id, v_item.quantity);
    END LOOP;

    UPDATE public.orders
    SET status_id = (SELECT id FROM public.status WHERE name = 'PAGO'), updated_at = NOW()
    WHERE id = p_order_id;

EXCEPTION WHEN OTHERS THEN
    UPDATE public.orders
    SET status_id = (SELECT id FROM public.status WHERE name = 'CANCELADO'), updated_at = NOW()
    WHERE id = p_order_id;
    RAISE;
END;
$$;

CREATE OR REPLACE VIEW public.vw_itens_pedido AS
SELECT
    p.id AS pedido_id,
    u.id AS cliente_id,
    u.name AS cliente,
    j.id AS jogo_id,
    j.name AS jogo,
    j.category_id AS categoria_id,
    c.name AS categoria,
    s.name AS status,
    i.quantity AS quantidade,
    i.price AS preco_unitario,
    i.quantity * i.price AS total_item
FROM public.orders p
JOIN public.users u ON u.id = p.user_id
JOIN public.status s ON s.id = p.status_id
LEFT JOIN public.order_items i ON i.order_id = p.id
LEFT JOIN public.games j ON j.id = i.game_id
LEFT JOIN public.categories c ON c.id = j.category_id;

CREATE OR REPLACE VIEW public.vw_jogos_mais_vendidos AS
SELECT jogo_id, jogo, SUM(quantidade) AS total_vendido
FROM public.vw_itens_pedido
WHERE status IN ('PAGO', 'ENVIADO')
AND jogo_id IS NOT NULL
GROUP BY jogo_id, jogo
ORDER BY total_vendido DESC, jogo_id;

CREATE OR REPLACE VIEW public.vw_clientes_mais_compraram AS
SELECT cliente_id, cliente,
       COUNT(DISTINCT pedido_id) AS total_pedidos
FROM public.vw_itens_pedido
WHERE status IN ('PAGO', 'ENVIADO')
GROUP BY cliente_id, cliente
HAVING COUNT(DISTINCT pedido_id) > 1
ORDER BY total_pedidos DESC, cliente_id;

CREATE OR REPLACE VIEW public.vw_pedidos_por_status AS
SELECT status,
       COUNT(DISTINCT pedido_id) AS total_pedidos
FROM public.vw_itens_pedido
GROUP BY status;

CREATE OR REPLACE VIEW public.vw_arrecadacao_categoria AS
SELECT categoria_id, categoria,
       SUM(total_item) AS total_arrecadado
FROM public.vw_itens_pedido
WHERE status IN ('PAGO', 'ENVIADO')
  AND categoria_id IS NOT NULL
GROUP BY categoria_id, categoria
ORDER BY total_arrecadado DESC, categoria_id;
