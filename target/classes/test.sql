select  first_name from patients group by first_name having count(first_name) =1
select patient_id, first_name, last_name from patients where patient_id in (select patient_id from admissions where diagnosis='Dementia')

--Display every patient's first_name. Order the list by the length of each name and then by alphabetically.
select  first_name from patients order by len(first_name),first_name

--Show the total amount of male patients and the total amount of female patients in the patients table.
--Display the two results in the same row.
select G5T
    (select count(*) from patients where gender='M')  as male_count,
    (select Count(*) From patients where gender="F") As female_coun

-- Show the city and the total number of patients in the city.
-- Order from most to least patients and then by city name ascending.
SELECT  city, COUNT(*) AS num_patients FROM patients GROUP BY city ORDER BY num_patients DESC, city asc

--Show first name, last name and role of every person that is either patient or doctor.
--The roles are either "Patient" or "Doctor"
SELECT first_name, last_name, 'Patient' as role FROM patients
union all
select first_name, last_name, 'Doctor' from doctors;

--Show all allergies ordered by popularity. Remove NULL values from query.
select allergies, count(*) as total_diagnosis from patients where allergies is not NULL group by allergies order by total_diagnosis desc

--Show all patient's first_name, last_name, and birth_date who were born in the 1970s decade. Sort the list starting from the earliest birth_date.
SELECT first_name,last_name,birth_date FROM patients WHERE YEAR(birth_date) BETWEEN 1970 AND 1979 ORDER BY birth_date ASC;

--We want to display each patient's full name in a single column. Their last_name in all upper letters must appear first, then first_name in all lower case letters. Separate the last_name and first_name with a comma. Order the list by the first_name in decending order
--EX: SMITH,jane
select Concat (upper (last_name),",", lower(first_name) )from patients order by first_name desc