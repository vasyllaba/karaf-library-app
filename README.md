# Start Cassandra and ActiveMQ
docker-compose up -d

# Check status
docker-compose ps

# View logs
docker-compose logs -f cassandra
docker-compose logs -f activemq

# Open Cassandra console:
docker exec -it cassandra-db cqlsh

# Start Karaf
./bin/karaf

####################################################################################################################


# Install basic features
feature:install http
feature:install http-whiteboard
feature:install aries-blueprint
feature:repo-add mvn:org.apache.cxf.karaf/apache-cxf/3.5.7/xml/features
feature:install -v cxf

# Install JMS support
bundle:install -s mvn:javax.jms/javax.jms-api/2.0.1

# Install dependencies
bundle:install -s mvn:io.netty/netty-common/4.0.56.Final
bundle:install -s mvn:io.netty/netty-buffer/4.0.56.Final
bundle:install -s mvn:io.netty/netty-transport/4.0.56.Final
bundle:install -s mvn:io.netty/netty-codec/4.0.56.Final
bundle:install -s mvn:io.netty/netty-handler/4.0.56.Final

bundle:install -s wrap:mvn:com.google.guava/guava/16.0.1
bundle:install -s wrap:mvn:io.dropwizard.metrics/metrics-core/3.2.6

bundle:install -s mvn:com.datastax.cassandra/cassandra-driver-core/3.6.0

# Install Jackson for JSON
bundle:install -s mvn:com.fasterxml.jackson.core/jackson-core/2.13.0
bundle:install -s mvn:com.fasterxml.jackson.core/jackson-databind/2.13.0
bundle:install -s mvn:com.fasterxml.jackson.core/jackson-annotations/2.13.0
bundle:install -s mvn:com.fasterxml.jackson.datatype/jackson-datatype-jsr310/2.13.0

# Install ActiveMQ client
feature:repo-add mvn:org.apache.activemq/activemq-karaf/5.16.6/xml/features --url
feature:install activemq-client

# Install your library modules (IN ORDER!)
bundle:install -s mvn:ua.nix.laba.library/library-api/1.1.0
bundle:install -s mvn:ua.nix.laba.library/library-persistence/1.1.0
bundle:install -s mvn:ua.nix.laba.library/library-jms/1.1.0
bundle:install -s mvn:ua.nix.laba.library/library-core/1.1.0
bundle:install -s mvn:ua.nix.laba.library/library-rest/1.1.0

####################################################################################################################

Test ActiveMQ

Web Console: http://localhost:8161/admin/
Default credentials: admin/admin (if authentication enabled)


###########################################################################################################
                                 REST
All services: http://localhost:8181/cxf/services

Book Management (/api/books)
http://localhost:8181/cxf/library ...

GET http://localhost:8181/cxf/library/api/books - Get all books
POST /api/books - Create new book
GET /api/books/{id} - Get book by ID
PUT /api/books/{id} - Update book
DELETE /api/books/{id} - Delete book
GET /api/books/search/author?q={author} - Search by author
GET /api/books/search/title?q={title} - Search by title

Reader Management (/api/readers)

POST /api/readers - Create new reader
GET /api/readers/{id} - Get reader by ID
PUT /api/readers/{id} - Update reader
DELETE /api/readers/{id} - Delete reader
GET /api/readers - Get all readers
GET /api/readers/search/email?q={email} - Find by email

Loan History (/api/loans)

GET /api/loans/reader/{readerId} - Get loans by reader
GET /api/loans/book/{bookId} - Get loans by book


############################################################################################

