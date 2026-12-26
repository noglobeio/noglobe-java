# Send a file to a customer

A company sends its customers a statement every month. This page builds that application with
Spring Boot, from an empty folder to a tested program:

- On the first days of a month a job makes a PDF for each customer, stores it in noglobe for 90
  days, and mails a link that works for 30.
- The customer opens the link from the mail. No account and no password are needed.
- A customer who is signed in to the web site of the company gets the same file through a link
  that works for five minutes only.
- The job can be started again at any time. Nobody gets two mails.

The files on this page are the whole application. They were run as they are here with Spring Boot
4.2.1 and Java 21, and with Spring Boot 3.5.16 and Java 17, against a noglobe 0.5 server. The mails
went to a test mail server. If you do not use Spring, the program in [Getting started](Getting-started.md)
shows the storage part alone.

- [Before you begin](#before-you-begin)
- [The project](#the-project)
- [Settings](#settings)
- [The connection to noglobe](#the-connection-to-noglobe)
- [Customers, and who has got a mail](#customers-and-who-has-got-a-mail)
- [The PDF](#the-pdf)
- [Store it and make the link](#store-it-and-make-the-link)
- [The mail](#the-mail)
- [The job](#the-job)
- [A short link for a customer who is signed in](#a-short-link-for-a-customer-who-is-signed-in)
- [Tests](#tests)
- [Try it](#try-it)
- [Why running the job twice is safe](#why-running-the-job-twice-is-safe)
- [What a link protects, and what not](#what-a-link-protects-and-what-not)

## Before you begin

Make a private bucket `statements` in the noglobe console, open it, and press **Connect an
application**. Leave **Store files** and **Read files and create links to them** switched on; the
application needs nothing else. [Getting started](Getting-started.md#2-make-a-bucket-and-a-key)
shows this step by step.

The console shows the two parts of the key once. Give them to the application as environment
variables, never in a file that goes into the repository:

```sh
export NOGLOBE_ACCESS_KEY=NK...
export NOGLOBE_SECRET_KEY=...
```

## The project

**`settings.gradle.kts`**

```kotlin
rootProject.name = "statements"
```

**`build.gradle.kts`**

```kotlin
plugins {
    java
    id("org.springframework.boot") version "4.2.1"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.example"
version = "1.0.0"

java {
    toolchain { languageVersion = JavaLanguageVersion.of(21) }
}

repositories { mavenCentral() }

dependencies {
    implementation("io.noglobe:noglobe-client:0.5.0")
    implementation("org.apache.pdfbox:pdfbox:3.0.8")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-mail")
    runtimeOnly("com.h2database:h2") // in production the driver of your database

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.security:spring-security-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test { useJUnitPlatform() }
```

With Spring Boot 3, `spring-boot-starter-webmvc` is called `spring-boot-starter-web`. Everything
else on this page stays the same. For Maven and for Gradle with Groovy, see
[Getting started](Getting-started.md#1-install-the-library).

**`src/main/java/com/example/statements/StatementsApplication.java`**

```java
package com.example.statements;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class StatementsApplication {
  public static void main(String[] args) {
    SpringApplication.run(StatementsApplication.class, args);
  }
}
```

## Settings

**`src/main/resources/application.yml`**

```yaml
noglobe:
  endpoint: https://files.example.com
  access-key: ${NOGLOBE_ACCESS_KEY}
  secret-key: ${NOGLOBE_SECRET_KEY}

statements:
  cron: "0 0 6 1-5 * *" # at 6 in the morning, from the 1st to the 5th
  from: statements@example.com

spring:
  mail:
    host: mail.example.com
    port: 587
```

`endpoint` is also the address in the links, so customers must be able to reach it. If the
application uses another address than they do, for example inside your own network, add
`public-endpoint` with the address for customers.

**`src/main/java/com/example/statements/NoglobeProperties.java`**

```java
package com.example.statements;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** The settings under {@code noglobe}. What is not set is {@code null}. */
@ConfigurationProperties("noglobe")
public record NoglobeProperties(
    String endpoint, String publicEndpoint, String accessKey, String secretKey, Admin admin) {

  public record Admin(String endpoint, String accessKey, String secretKey) {
    @Override
    public String toString() {
      return "Admin[" + endpoint + "]";
    }
  }

  /** A record prints all of its fields. The secret key must not get into a log like that. */
  @Override
  public String toString() {
    return "NoglobeProperties[" + endpoint + "]";
  }
}
```

## The connection to noglobe

**`src/main/java/com/example/statements/NoglobeConfig.java`**

```java
package com.example.statements;

import io.noglobe.client.NoglobeAdmin;
import io.noglobe.client.NoglobeClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(NoglobeProperties.class)
public class NoglobeConfig {

  /** Files and links. One object for the whole application; any number of threads can use it. */
  @Bean
  NoglobeClient storage(NoglobeProperties settings) {
    return NoglobeClient.builder()
        .endpoint(settings.endpoint())
        .publicEndpoint(settings.publicEndpoint())
        .accessKey(settings.accessKey())
        .secretKey(settings.secretKey())
        .build();
  }

  /** Buckets, users and keys. Only there if {@code noglobe.admin.access-key} is set. */
  @Bean
  @ConditionalOnProperty("noglobe.admin.access-key")
  NoglobeAdmin storageAdmin(NoglobeProperties settings) {
    return NoglobeAdmin.builder()
        .endpoint(settings.admin().endpoint())
        .accessKey(settings.admin().accessKey())
        .secretKey(settings.admin().secretKey())
        .build();
  }
}
```

Nothing is opened here and nothing has to be closed: the library signs each request with the key. If
the address is not an address or a key is missing, `build()` fails and the application does not
start. Whether the key is right shows at the first request.

**Most applications do not need the second bean**, and this one runs without it. It is useful for a
program that prepares the storage, for example in a test environment that is made anew each time:

**`src/main/java/com/example/statements/StorageSetup.java`**

```java
package com.example.statements;

import io.noglobe.client.CreateBucketRequest;
import io.noglobe.client.NoglobeAdmin;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Makes the bucket when the application starts, if there is none. */
@Component
@ConditionalOnProperty("noglobe.admin.access-key")
class StorageSetup implements ApplicationRunner {
  private final NoglobeAdmin admin;

  StorageSetup(NoglobeAdmin admin) {
    this.admin = admin;
  }

  @Override
  public void run(ApplicationArguments args) {
    boolean there = admin.listBuckets().buckets().stream()
        .anyMatch(bucket -> bucket.name().equals(StatementService.BUCKET));
    if (!there) {
      admin.createBucket(new CreateBucketRequest(StatementService.BUCKET));
    }
  }
}
```

Give it a key of its own with the settings `noglobe.admin.endpoint`, `noglobe.admin.access-key` and
`noglobe.admin.secret-key`. [Administration](Administration.md) says what such a key may do.

## Customers, and who has got a mail

The application has to remember who has got a mail. A small table does that.

**`src/main/resources/schema.sql`**

```sql
create table if not exists customer (
  id    bigint primary key,
  name  varchar(200) not null,
  email varchar(200) not null,
  login varchar(100) not null unique
);

create table if not exists statement_mail (
  customer_id bigint not null references customer (id),
  period      varchar(7) not null, -- such as 2026-12
  sent_at     timestamp default current_timestamp not null,
  primary key (customer_id, period)
);
```

Spring runs this file only for a database in memory. In production, make the tables with the tool that
you use for all others.

**`src/main/java/com/example/statements/Customer.java`**

```java
package com.example.statements;

/** {@code login} is the name with which the customer signs in to the web site. */
public record Customer(long id, String name, String email, String login) {}
```

**`src/main/java/com/example/statements/Customers.java`**

```java
package com.example.statements;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class Customers {
  private final JdbcClient db;

  Customers(JdbcClient db) {
    this.db = db;
  }

  /** Everybody who has not got the mail for this month yet. */
  public List<Customer> waitingFor(YearMonth month) {
    return db.sql("""
            select id, name, email, login from customer
            where id not in (select customer_id from statement_mail where period = ?)
            order by id""")
        .param(month.toString())
        .query(Customer.class)
        .list();
  }

  public void mailSent(Customer customer, YearMonth month) {
    db.sql("insert into statement_mail (customer_id, period) values (?, ?)")
        .params(customer.id(), month.toString())
        .update();
  }

  /** The customer with this login, if there is a statement for the month. */
  public Optional<Customer> withStatement(String login, YearMonth month) {
    return db.sql("""
            select id, name, email, login from customer
            join statement_mail on customer_id = id
            where login = ? and period = ?""")
        .params(login, month.toString())
        .query(Customer.class)
        .optional();
  }
}
```

## The PDF

This one has two lines. Yours comes from the program that makes your documents; all that matters is
that there are bytes in the end.

**`src/main/java/com/example/statements/StatementPdf.java`**

```java
package com.example.statements;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.YearMonth;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts.FontName;
import org.springframework.stereotype.Component;

@Component
public class StatementPdf {

  public byte[] make(Customer customer, YearMonth month) {
    try (var document = new PDDocument(); var bytes = new ByteArrayOutputStream()) {
      var page = new PDPage(PDRectangle.A4);
      document.addPage(page);
      try (var content = new PDPageContentStream(document, page)) {
        content.beginText();
        content.setFont(new PDType1Font(FontName.HELVETICA), 14);
        content.setLeading(20);
        content.newLineAtOffset(72, 760);
        content.showText("Statement " + month);
        content.newLine();
        content.showText("Customer number " + customer.id());
        content.endText();
      }
      document.save(bytes);
      return bytes.toByteArray();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
```

If the PDF is a file on the disk, use `uploadFile`. If it comes as a stream, for example as a
`MultipartFile` that somebody sends to your application, give `upload` the stream and its size:
`file.getInputStream(), file.getSize()`. Both are on the page [Files](Files.md#upload).

## Store it and make the link

**`src/main/java/com/example/statements/StatementService.java`**

```java
package com.example.statements;

import io.noglobe.client.NoglobeClient;
import io.noglobe.client.UploadOptions;
import java.time.Duration;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class StatementService {
  static final String BUCKET = "statements";
  private static final Duration KEEP = Duration.ofDays(90);
  private static final Duration MAIL_LINK = Duration.ofDays(30);
  private static final Duration SHORT_LINK = Duration.ofMinutes(5);

  private final NoglobeClient storage;
  private final StatementPdf pdf;
  private final StatementMail mail;
  private final Customers customers;

  StatementService(NoglobeClient storage, StatementPdf pdf, StatementMail mail, Customers customers) {
    this.storage = storage;
    this.pdf = pdf;
    this.mail = mail;
    this.customers = customers;
  }

  /** Makes, stores and mails one statement. If a step fails, call it again: it begins anew. */
  public void send(Customer customer, YearMonth month) {
    storage.upload(BUCKET, key(customer, month), pdf.make(customer, month),
        new UploadOptions().expiresIn(KEEP));
    mail.send(customer, title(month), link(customer, month, MAIL_LINK));
    customers.mailSent(customer, month);
  }

  /** For somebody who has just signed in and presses "Download". */
  public String shortLink(Customer customer, YearMonth month) {
    return link(customer, month, SHORT_LINK);
  }

  private String link(Customer customer, YearMonth month, Duration life) {
    return storage.createLink(BUCKET, key(customer, month), life, title(month) + ".pdf");
  }

  /** Such as 2026/12/customer-1842.pdf: the same for each attempt. It can be read in the link. */
  static String key(Customer customer, YearMonth month) {
    return month.toString().replace('-', '/') + "/customer-" + customer.id() + ".pdf";
  }

  /** Such as "Statement December 2026". */
  private static String title(YearMonth month) {
    return "Statement " + month.format(DateTimeFormatter.ofPattern("MMMM uuuu", Locale.ENGLISH));
  }
}
```

- `upload` sends the type `application/pdf` by itself, because the key ends with `.pdf`.
- `expiresIn(KEEP)` tells the server to delete the file after 90 days. You need no clean-up job.
- `createLink` calculates the link in your program. It does not ask the server, so it costs nothing,
  and it does not notice if there is no such file. That is why the upload comes first.
- The last argument of `createLink` is the name under which the browser saves the file. Without it, the
  browser shows the PDF.

## The mail

**`src/main/java/com/example/statements/StatementMail.java`**

```java
package com.example.statements;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

@Component
public class StatementMail {
  private final JavaMailSender mail;
  private final String from;

  StatementMail(JavaMailSender mail, @Value("${statements.from}") String from) {
    this.mail = mail;
    this.from = from;
  }

  public void send(Customer customer, String title, String link) {
    String text = """
        Hello %s,

        your statement is ready:
        %s

        The link works for 30 days. Please do not forward it:
        whoever has it can open your statement.
        """.formatted(customer.name(), link);
    String html = """
        <p>Hello %s,</p>
        <p>your statement is ready: <a href="%s">%s</a></p>
        <p>The link works for 30 days. Please do not forward it:
        whoever has it can open your statement.</p>
        """.formatted(HtmlUtils.htmlEscape(customer.name()), HtmlUtils.htmlEscape(link), title);

    mail.send(message -> {
      var helper = new MimeMessageHelper(message, true, "UTF-8");
      helper.setFrom(from);
      helper.setTo(customer.email());
      helper.setSubject(title);
      helper.setText(text, html);
    });
  }
}
```

The link is long, about 500 characters. In the HTML part nobody sees that. `htmlEscape` is needed for it
too, because there are `&` in it.

## The job

**`src/main/java/com/example/statements/StatementJob.java`**

```java
package com.example.statements;

import io.noglobe.client.NoglobeException;
import java.io.UncheckedIOException;
import java.time.YearMonth;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class StatementJob {
  private static final Logger log = LoggerFactory.getLogger(StatementJob.class);

  private final Customers customers;
  private final StatementService statements;

  StatementJob(Customers customers, StatementService statements) {
    this.customers = customers;
    this.statements = statements;
  }

  @Scheduled(cron = "${statements.cron}")
  public void lastMonth() {
    run(YearMonth.now().minusMonths(1));
  }

  /** Goes on with the next customer if one fails; the next run tries that one again. */
  public void run(YearMonth month) {
    for (Customer customer : customers.waitingFor(month)) {
      try {
        statements.send(customer, month);
        log.info("statement {} sent to customer {}", month, customer.id());
      } catch (NoglobeException e) {
        // The server answered, but refused: status, code and request are in the text of the error.
        log.error("statement {} for customer {} was not stored", month, customer.id(), e);
        if (e.status() == 403) {
          return; // A wrong key or policy is wrong for everybody.
        }
      } catch (UncheckedIOException | MailException e) {
        // No connection to the storage, or the mail server does not take the mail.
        log.warn("statement {} for customer {} has to wait for the next run", month, customer.id(), e);
        if (Thread.currentThread().isInterrupted()) {
          return; // The application is shutting down.
        }
      }
    }
  }
}
```

The library has tried a broken connection or an overloaded server three times before it throws, so the
job needs no loop of its own for that. More about it is in
[Errors and retries](Errors-and-retries.md).

Log the number of the customer, but not the link: whoever can read the log could open the file.

## A short link for a customer who is signed in

**`src/main/java/com/example/statements/StatementController.java`**

```java
package com.example.statements;

import java.net.URI;
import java.security.Principal;
import java.time.YearMonth;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class StatementController {
  private final Customers customers;
  private final StatementService statements;

  StatementController(Customers customers, StatementService statements) {
    this.customers = customers;
    this.statements = statements;
  }

  /** For example /statements/2026-12. Sends the browser on to the file. */
  @GetMapping("/statements/{month}")
  ResponseEntity<Void> open(@PathVariable YearMonth month, Principal signedIn) {
    Customer customer = customers.withStatement(signedIn.getName(), month)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    return ResponseEntity.status(HttpStatus.FOUND)
        .location(URI.create(statements.shortLink(customer, month)))
        .cacheControl(CacheControl.noStore())
        .build();
  }
}
```

The customer is taken from the sign-in and never from the address, so nobody can ask for the statement
of somebody else. The file goes from noglobe to the browser directly; your application does not carry
its bytes.

Without any more settings, Spring Security asks for a sign-in on every page. Connect it with the
accounts of your customers as you do in your other applications.

## Tests

This test needs neither a noglobe server nor a mail server. Mockito replaces both.

**`src/test/java/com/example/statements/StatementsTest.java`**

```java
package com.example.statements;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.noglobe.client.NoglobeClient;
import io.noglobe.client.NoglobeException;
import io.noglobe.client.UploadOptions;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.time.Duration;
import java.time.YearMonth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(properties = {"noglobe.access-key=test", "noglobe.secret-key=test"})
class StatementsTest {
  private static final YearMonth DECEMBER = YearMonth.of(2026, 12);
  private static final String KEY = "2026/12/customer-1842.pdf";
  private static final String NAME = "Statement December 2026.pdf";

  @MockitoBean NoglobeClient storage;
  @MockitoBean JavaMailSender mail;
  @Autowired StatementJob job;
  @Autowired JdbcClient db;
  @Autowired WebApplicationContext web;

  @BeforeEach
  void oneCustomer() {
    db.sql("delete from statement_mail").update();
    db.sql("delete from customer").update();
    db.sql("insert into customer values (1842, 'Anna <3', 'anna@example.com', 'anna')").update();
    when(storage.createLink("statements", KEY, Duration.ofDays(30), NAME)).thenReturn("https://files.example.com/a?b=1&c=2");
    when(storage.createLink("statements", KEY, Duration.ofMinutes(5), NAME)).thenReturn("https://files.example.com/short");
  }

  @Test
  void theMailHasTheLinkAndIsSentOnce() throws Exception {
    job.run(DECEMBER);
    job.run(DECEMBER);

    verify(storage, times(1)).upload(eq("statements"), eq(KEY), any(byte[].class), any(UploadOptions.class));
    var sent = ArgumentCaptor.forClass(MimeMessagePreparator.class);
    verify(mail, times(1)).send(sent.capture());
    var message = new MimeMessage((Session) null);
    sent.getValue().prepare(message);
    var source = new java.io.ByteArrayOutputStream();
    message.writeTo(source);
    assertThat(source.toString())
        .contains("To: anna@example.com", "Hello Anna &lt;3", "href=\"https://files.example.com/a?b=1&amp;c=2\"");
  }

  @Test
  void aRefusedUploadIsRepeatedByTheNextRun() {
    when(storage.upload(any(), any(), any(byte[].class), any()))
        .thenThrow(new NoglobeException(507, "InsufficientStorage", "no space left", "1"))
        .thenReturn(null);
    job.run(DECEMBER);
    verify(mail, never()).send(any(MimeMessagePreparator.class));
    job.run(DECEMBER);
    verify(mail, times(1)).send(any(MimeMessagePreparator.class));
  }

  @Test
  void onlyTheOwnerGetsTheShortLink() throws Exception {
    job.run(DECEMBER);
    MockMvc browser = MockMvcBuilders.webAppContextSetup(web).apply(springSecurity()).build();
    browser.perform(get("/statements/2026-12").with(user("anna"))).andExpect(redirectedUrl("https://files.example.com/short"));
    browser.perform(get("/statements/2026-12").with(user("ben"))).andExpect(status().isNotFound());
    browser.perform(get("/statements/2026-11").with(user("anna"))).andExpect(status().isNotFound());
    browser.perform(get("/statements/2026-12").accept("application/json")).andExpect(status().isUnauthorized());
  }
}
```

`NoglobeException` has a public constructor for tests like the second one. How to test against a real
server is in [Configuration](Configuration.md#testing-an-application).

## Try it

Start a server on your own computer as the
[quick start](https://noglobe.io/docs/quick-start.html) shows, make the bucket and the key there, and
save two customers for the database in memory:

**`customers.sql`**

```sql
insert into customer values (1842, 'Anna Example', 'anna@example.com', 'anna');
insert into customer values (1843, 'Ben Example', 'ben@example.com', 'ben');
```

Then let the job run every ten seconds instead of once a day. `localhost:3025` stands for a mail server
for tests; use whichever you have.

**`try.sh`**

```sh
gradle bootRun --args="--noglobe.endpoint=http://localhost:9000 \
  --statements.cron='*/10 * * * * *' \
  --spring.sql.init.data-locations=file:customers.sql \
  --spring.mail.host=localhost --spring.mail.port=3025 \
  --spring.security.user.name=anna --spring.security.user.password=secret"
```

The log shows each customer once, however often the job runs. For the statement of December:

```text
statement 2026-12 sent to customer 1842
statement 2026-12 sent to customer 1843
```

Open the link from the mail. Then open `http://localhost:8080/statements/2026-12` with the last month
in it and sign in as `anna`: the browser downloads the same file.

## Why running the job twice is safe

- **The key is made of the customer and the month.** A second attempt replaces the same file instead
  of adding another one. The new file has its own 90 days, and a link that was sent before opens it.
- **The mail is written down after it was sent.** The next run takes only customers who are not in the table.
- **A crash between the mail and the table** is the one case in which somebody gets the mail twice. The other
  order would lose a mail in the same case, and nobody would notice that.
- **Two copies of the application** that run the job at the same moment would both send. Let only one of
  them run it.

If a file must never be replaced, upload it with `overwrite(false)`. The second attempt then fails
with the code `PreconditionFailed`; see [Files](Files.md#do-not-replace-a-file).

## What a link protects, and what not

- **It opens one file, for reading.** The bucket stays private. Changing anything in the link, such as the
  number of the customer or the end, makes it invalid.
- **It is the key to this file.** Whoever has it can open it, also after the mail was forwarded, as
  often as they like, until it ends. noglobe does not know who opened it.
- **What is in the key and in the name of the file can be read in the link.** Use a number of your own, never
  a name, a birthday or an account number.
- **It ends** after its time, when the file is deleted, or when the access key that made it is disabled. A
  single link cannot be taken back: delete the file. See [Links](Links.md#end-a-link-early).
- **For very sensitive files,** do not mail a link to the file at all. Mail the address of your own page, let the
  customer sign in, and hand out the short link from the [controller](#a-short-link-for-a-customer-who-is-signed-in).
