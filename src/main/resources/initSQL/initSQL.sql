create table article
(
    a_id          INTEGER
        primary key autoincrement,
    a_title       TEXT not null
        unique
        unique,
    a_label       TEXT not null,
    a_resume      TEXT,
    a_create_time TEXT,
    a_content     TEXT,
    a_modify_time TEXT,
    a_author      TEXT    default '尼晨阳',
    a_priority    TEXT    default 'Normal',
    a_keyword     TEXT,
    a_authority   INTEGER default 1
);

create table city_id
(
    c_id   INTEGER
        primary key,
    c_name TEXT not null
);

create table civil_code
(
    cc_id      INTEGER
        primary key autoincrement,
    cc_volume  TEXT not null,
    cc_chapter TEXT not null,
    cc_section TEXT,
    cc_title   TEXT not null,
    cc_content TEXT not null
);

create table comment
(
    cid   INTEGER
        primary key autoincrement,
    name  TEXT not null,
    value TEXT not null,
    time  TEXT not null
);

create table comments
(
    cid   INTEGER
        primary key autoincrement,
    uid   INTEGER not null,
    aid   INTEGER,
    type  INTEGER not null,
    value TEXT    not null,
    ctime TEXT    not null
);

create table configure
(
    active_users INTEGER not null
);

create table drugs
(
    DrugID                INTEGER
        primary key autoincrement,
    GenericName           TEXT not null,
    BrandName             TEXT,
    Classification        TEXT,
    Uses                  TEXT,
    DosageForm            TEXT,
    Strength              TEXT,
    AdministrationRoute   TEXT,
    Manufacturer          TEXT,
    ApprovalDate          TEXT,
    ExpiryDate            TEXT,
    StorageConditions     TEXT,
    Warnings              TEXT,
    SideEffects           TEXT,
    Contraindications     TEXT,
    Interactions          TEXT,
    PregnancyCategory     TEXT,
    LactationCategory     TEXT,
    PediatricUse          TEXT,
    GeriatricUse          TEXT,
    OverdoseInformation   TEXT,
    PrescriptionRequired  INTEGER,
    AdditionalInformation TEXT
);

create table files
(
    fid  INTEGER
        primary key autoincrement,
    name TEXT not null,
    path TEXT not null,
    type TEXT not null
);

create table gallery
(
    gid     INTEGER
        primary key autoincrement,
    path    TEXT              not null,
    info    TEXT              not null,
    status  INTEGER default 1 not null,
    display INTEGER default 0
);

create table label
(
    l_id   INTEGER
        primary key autoincrement,
    l_name TEXT not null
);

create table logs
(
    lid   INTEGER
        primary key autoincrement,
    type  TEXT not null,
    value TEXT not null,
    time  TEXT not null
);

create table mt_body_parts
(
    id   integer      not null
        constraint mt_body_parts_pk
            primary key autoincrement,
    name varchar(100) not null
);

create table mt_diseases
(
    id          integer      not null
        constraint mt_diseases_pk
            primary key autoincrement,
    name        varchar(200) not null,
    description text         not null
);

create table mt_symptoms
(
    id          integer      not null
        constraint mt_symptoms_pk
            primary key autoincrement,
    name        varchar(200) not null,
    description text
);

create table mt_body_part_symptoms
(
    id           integer not null
        constraint mt_body_part_symptoms_pk
            primary key autoincrement,
    body_part_id integer not null
        constraint mt_body_part_symptoms_mt_body_parts_id_fk
            references mt_body_parts,
    symptom_id   integer not null
        constraint mt_body_part_symptoms_mt_symptoms_id_fk
            references mt_symptoms
);

create table mt_symptom_diseases
(
    id         integer not null
        constraint mt_symptom_diseases_pk
            primary key autoincrement,
    symptom_id integer not null
        constraint mt_symptom_diseases_mt_symptoms_id_fk
            references mt_symptoms,
    disease_id integer not null
        constraint mt_symptom_diseases_mt_diseases_id_fk
            references mt_diseases
);

create table note
(
    n_id    INTEGER
        primary key autoincrement,
    n_time  TEXT not null,
    n_value TEXT,
    n_like  INTEGER default 0,
    n_show  INTEGER default 1
);

create table note_comment
(
    nc_id      INTEGER
        primary key autoincrement,
    nc_note_id INTEGER                                     not null,
    nc_value   TEXT                                        not null,
    nc_name    TEXT default '匿名'                         not null,
    nc_time    TEXT default (datetime('now', 'localtime')) not null
);

create table phrases
(
    p_id       integer           not null
        constraint phrases_pk
            primary key autoincrement,
    p_english  text              not null,
    p_chinese  text              not null,
    p_analysis text              not null,
    p_type     integer default 0 not null,
    p_key      integer default 0 not null
);
-- p_type: 0:words, 1:phrases, 2:sentences

create table posts
(
    p_id      integer                                        not null
        constraint posts_pk
            primary key autoincrement,
    p_nick    varchar(200)                                   not null,
    p_title   varchar(255)                                   not null,
    p_content text                                           not null,
    p_like    integer default 0                              not null,
    p_view    integer                                        not null,
    p_time    date    default (datetime('now', 'localtime')) not null,
    p_cover   varchar(512)                                   not null
);

create table posts_comment
(
    pc_id    integer                                        not null
        constraint posts_comment_pk
            primary key,
    p_id     integer                                        not null
        constraint posts_comment_posts_p_id_fk
            references posts,
    pc_value varchar(512)                                   not null,
    pc_nick  varchar(255)                                   not null,
    pc_time  date    default (datetime('now', 'localtime')) not null,
    pc_like  integer default 0                              not null
);

create table sqlite_master
(
    type     TEXT,
    name     TEXT,
    tbl_name TEXT,
    rootpage INT,
    sql      TEXT
);

create table sqlite_sequence
(
    name,
    seq
);

create table users
(
    uid      INTEGER
        primary key autoincrement,
    name     TEXT                  not null,
    password TEXT                  not null,
    resume   TEXT,
    status   INTEGER,
    logo     TEXT,
    type     TEXT default 'Normal' not null
);





