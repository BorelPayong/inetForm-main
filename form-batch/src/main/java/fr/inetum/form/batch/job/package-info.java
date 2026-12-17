/**
 * Configurations des jobs ({@code @Configuration} declarant Job, Steps, reader, processor, writer).
 * <p>
 * Pour de gros volumes : lecture par {@code JdbcPagingItemReader} (pagination par cle, pas par OFFSET),
 * ecriture deleguee a un service de form-application.
 */
package fr.inetum.form.batch.job;
