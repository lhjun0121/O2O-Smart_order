create table if not exists t_user(
    id varchar(100) primary key,
    name varchar(100) not null,
    pass varchar(100) not null,
    stamps integer default 0
);

create table if not exists t_product(
    id integer primary key autoincrement,
    name varchar(100) not null,
    type varchar(20) not null,
    price integer not null,
    img varchar(100) not null
);

create  table if not exists t_order(
    o_id  integer primary key autoincrement,
    user_id varchar(100) not null,
    order_table varchar(20),
    order_time integer default (strftime('%s', 'now') * 1000),
    completed char(1) default 'N',
    constraint fk_order_user foreign key (user_id) references t_user(id) on delete cascade
);

create table if not exists  t_order_detail(
    d_id integer primary key autoincrement,
    order_id integer not null,
    product_id integer not null,
    quantity integer not null default 1,
    constraint fk_order_detail_product foreign key (product_id) references t_product(id) on delete cascade,
    constraint fk_order_detail_order foreign key(order_id) references t_order(o_id) on delete cascade
);

create table if not exists t_stamp(
    id integer primary key autoincrement,
    user_id varchar(100) not null,
    order_id integer not null,
    quantity integer not null default 1,
    constraint fk_stamp_user foreign key (user_id) references t_user(id) on delete cascade,
    constraint fk_stamp_order foreign key (order_id) references t_order(o_id) on delete cascade
);

create table if not exists t_comment(
    id integer primary key autoincrement,
    user_id varchar(100) not null,
    product_id integer not null,
    rating float not null default 1,
    comment varchar(200),
    constraint fk_comment_user foreign key(user_id) references t_user(id) on delete cascade,
    constraint fk_comment_product foreign key(product_id) references t_product(id) on delete cascade
);

INSERT INTO t_user (id, name, pass, stamps) VALUES ('id 01', 'name 01', 'pass 01', 04);
INSERT INTO t_user (id, name, pass, stamps) VALUES ('id 02', 'name 02', 'pass 02', 01);
INSERT INTO t_user (id, name, pass, stamps) VALUES ('id 03', 'name 03', 'pass 03', 03);
INSERT INTO t_user (id, name, pass, stamps) VALUES ('id 04', 'name 04', 'pass 04', 04);
INSERT INTO t_user (id, name, pass, stamps) VALUES ('id 05', 'name 05', 'pass 05', 05);
INSERT INTO t_user (id, name, pass, stamps) VALUES ('id 06', 'name 06', 'pass 06', 06);
INSERT INTO t_user (id, name, pass, stamps) VALUES ('id 07', 'name 07', 'pass 07', 07);
INSERT INTO t_user (id, name, pass, stamps) VALUES ('id 08', 'name 08', 'pass 08', 08);
INSERT INTO t_user (id, name, pass, stamps) VALUES ('id 09', 'name 09', 'pass 09', 09);
INSERT INTO t_user (id, name, pass, stamps) VALUES ('id 10', 'name 10', 'pass 10',  20);

INSERT INTO t_product (name, type, price, img) VALUES ('아메리카노', 'coffee', 4100, 'coffee1.png');
INSERT INTO t_product (name, type, price, img) VALUES ('카페라떼', 'coffee', 4500, 'coffee2.png');
INSERT INTO t_product (name, type, price, img) VALUES ('카라멜 마끼아또', 'coffee', 4800, 'coffee3.png');
INSERT INTO t_product (name, type, price, img) VALUES ('카푸치노', 'coffee', 4800, 'coffee4.png');
INSERT INTO t_product (name, type, price, img) VALUES ('모카라떼', 'coffee', 4800, 'coffee5.png');
INSERT INTO t_product (name, type, price, img) VALUES ('민트라떼', 'coffee', 4300, 'coffee6.png');
INSERT INTO t_product (name, type, price, img) VALUES ('화이트 모카라떼', 'coffee', 4800, 'coffee7.png');
INSERT INTO t_product (name, type, price, img) VALUES ('자몽에이드', 'tea', 5100, 'coffee8.png');
INSERT INTO t_product (name, type, price, img) VALUES ('레몬에이드', 'tea', 5100, 'coffee9.png');
INSERT INTO t_product (name, type, price, img) VALUES ('초코칩 쿠키', 'cookie', 1500, 'cookie.png');

INSERT INTO t_comment (user_id, product_id, rating, comment) VALUES ('id 01', 01, 01, '신맛 강한 커피는 좀 별루네요.');
INSERT INTO t_comment (user_id, product_id, rating, comment) VALUES ('id 02', 01, 02, '커피 맛을 좀 신경 써야 할 것 같네요.');
INSERT INTO t_comment (user_id, product_id, rating, comment) VALUES ('id 03', 01, 3.5, '그냥 저냥');
INSERT INTO t_comment (user_id, product_id, rating, comment) VALUES ('id 04', 04, 2.5, '갠춘한 맛');
INSERT INTO t_comment (user_id, product_id, rating, comment) VALUES ('id 05', 05, 05, 'SoSSo');
INSERT INTO t_comment (user_id, product_id, rating, comment) VALUES ('id 06', 06, 1, '그냥 저냥 먹을만함');
INSERT INTO t_comment (user_id, product_id, rating, comment) VALUES ('id 07', 07, 2, '이집 화이트 모카라떼가 젤 나은듯');
INSERT INTO t_comment (user_id, product_id, rating, comment) VALUES ('id 08', 08, 3, '자몽 특유의 맛이 살아있네요.');
INSERT INTO t_comment (user_id, product_id, rating, comment) VALUES ('id 09', 08, 4.5, '수제 자몽에이드라 그런지 맛나요.');
INSERT INTO t_comment (user_id, product_id, rating, comment) VALUES ('id 10', 10, 5, '초코칩 쿠키 먹으로 여기 옵니다.');

INSERT INTO t_order (user_id, order_table) VALUES ('id 01', 'order_table 01');
INSERT INTO t_order (user_id, order_table) VALUES ('id 02', 'order_table 02');
INSERT INTO t_order (user_id, order_table) VALUES ('id 03', 'order_table 03');
INSERT INTO t_order (user_id, order_table) VALUES ('id 04', 'order_table 04');
INSERT INTO t_order (user_id, order_table) VALUES ('id 05', 'order_table 05');
INSERT INTO t_order (user_id, order_table) VALUES ('id 06', 'order_table 06');
INSERT INTO t_order (user_id, order_table) VALUES ('id 07', 'order_table 07');
INSERT INTO t_order (user_id, order_table) VALUES ('id 08', 'order_table 08');
INSERT INTO t_order (user_id, order_table) VALUES ('id 09', 'order_table 09');
INSERT INTO t_order (user_id, order_table) VALUES ('id 10', 'order_table 10');

INSERT INTO t_order_detail (order_id, product_id, quantity) VALUES (01, 01, 01);
INSERT INTO t_order_detail (order_id, product_id, quantity) VALUES (01, 02, 03);
INSERT INTO t_order_detail (order_id, product_id, quantity) VALUES (02, 08, 01);
INSERT INTO t_order_detail (order_id, product_id, quantity) VALUES (03, 03, 03);
INSERT INTO t_order_detail (order_id, product_id, quantity) VALUES (04, 04, 04);
INSERT INTO t_order_detail (order_id, product_id, quantity) VALUES (05, 05, 05);
INSERT INTO t_order_detail (order_id, product_id, quantity) VALUES (06, 06, 06);
INSERT INTO t_order_detail (order_id, product_id, quantity) VALUES (07, 07, 07);
INSERT INTO t_order_detail (order_id, product_id, quantity) VALUES (08, 08, 08);
INSERT INTO t_order_detail (order_id, product_id, quantity) VALUES (09, 09, 09);
INSERT INTO t_order_detail (order_id, product_id, quantity) VALUES (10, 8, 10);
INSERT INTO t_order_detail (order_id, product_id, quantity) VALUES (10, 10, 10);


INSERT INTO t_stamp (user_id, order_id, quantity) VALUES ('id 01', 1, 04);
INSERT INTO t_stamp (user_id, order_id, quantity) VALUES ('id 02', 2, 01);
INSERT INTO t_stamp (user_id, order_id, quantity) VALUES ('id 03', 3, 03);
INSERT INTO t_stamp (user_id, order_id, quantity) VALUES ('id 04', 4, 04);
INSERT INTO t_stamp (user_id, order_id, quantity) VALUES ('id 05', 5, 05);
INSERT INTO t_stamp (user_id, order_id, quantity) VALUES ('id 06', 6, 06);
INSERT INTO t_stamp (user_id, order_id, quantity) VALUES ('id 07', 7, 07);
INSERT INTO t_stamp (user_id, order_id, quantity) VALUES ('id 08', 8, 08);
INSERT INTO t_stamp (user_id, order_id, quantity) VALUES ('id 09', 9, 09);
INSERT INTO t_stamp (user_id, order_id, quantity) VALUES ('id 10', 10, 20);
