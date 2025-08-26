
DROP TABLE IF EXISTS `inbox_timeline_status`;

CREATE TABLE `inbox_timeline_status` (
  `id` int(11) NOT NULL,
  `role` varchar(255) NOT NULL,
  `status` varchar(255) NOT NULL
  
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

insert into inbox_timeline_status values
(1, "Applied Job", "CANDIDATE"),
(2, "Approve", "CANDIDATE"),
(4, "Reject", "CANDIDATE"),
(5, "Interview Request Send", "CANDIDATE"),
(6, "Interview Request Accept", "CANDIDATE"),
(7, "Interview Request Reject", "CANDIDATE"),
(8, "Interview Attended", "CANDIDATE"),
(9, "Interview Not Attended", "CANDIDATE"),
(10, "Completed", "CANDIDATE"),

(11, "Applied Job", "COMPANY"),
(12, "Approve", "COMPANY"),
(14, "Reject", "COMPANY"),
(15, "Interview Request Send", "COMPANY"),
(16, "Interview Request Accept", "COMPANY"),
(17, "Interview Request Reject", "COMPANY"),
(18, "Interview Attended", "COMPANY"),
(19, "Interview Not Attended", "COMPANY"),
(20, "Completed", "COMPANY");