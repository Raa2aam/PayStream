CREATE DATABASE IF NOT EXISTS paystream_ingestor;
CREATE DATABASE IF NOT EXISTS paystream_processor;
GRANT ALL PRIVILEGES ON paystream_ingestor.* TO 'paystream'@'%';
GRANT ALL PRIVILEGES ON paystream_processor.* TO 'paystream'@'%';
FLUSH PRIVILEGES;