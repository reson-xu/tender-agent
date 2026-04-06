create table if not exists knowledge_base (
    id bigserial primary key,
    name varchar(128) not null,
    description varchar(2048),
    status varchar(32) not null,
    created_at timestamp not null,
    updated_at timestamp not null
);

create table if not exists knowledge_file (
    id bigserial primary key,
    knowledge_base_id bigint not null references knowledge_base (id),
    file_name varchar(255) not null,
    content_type varchar(255),
    file_size bigint,
    storage_bucket varchar(128) not null,
    storage_key varchar(512) not null,
    index_status varchar(32) not null,
    error_message varchar(1024),
    created_at timestamp not null,
    updated_at timestamp not null
);

create index if not exists idx_knowledge_file_kb_id on knowledge_file (knowledge_base_id);

create table if not exists knowledge_file_payload (
    knowledge_file_id bigint primary key references knowledge_file (id),
    content bytea not null
);

create table if not exists knowledge_chunk (
    id bigserial primary key,
    knowledge_file_id bigint not null references knowledge_file (id),
    chunk_no integer not null,
    content text not null,
    page_no integer,
    token_count integer
);

create index if not exists idx_knowledge_chunk_file_id on knowledge_chunk (knowledge_file_id);

create table if not exists knowledge_index_task (
    id bigserial primary key,
    knowledge_file_id bigint not null references knowledge_file (id),
    task_status varchar(32) not null,
    retry_count integer not null,
    error_message varchar(1024),
    started_at timestamp,
    finished_at timestamp
);

create index if not exists idx_knowledge_index_task_file_id on knowledge_index_task (knowledge_file_id);
