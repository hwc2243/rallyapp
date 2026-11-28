class PendingResultSubmission {
  const PendingResultSubmission({
    required this.submissionId,
    required this.checkpointId,
    required this.actualArrival,
    required this.timingPlanVersion,
    required this.expectedArrival,
    required this.appliedTaMillis,
    required this.varianceMillis,
    required this.points,
    required this.result,
    this.status = 'PENDING',
  });
  factory PendingResultSubmission.fromJson(Map<String, dynamic> json) =>
      PendingResultSubmission(
        submissionId: json['submissionId'] as String,
        checkpointId: (json['checkpointId'] as num).toInt(),
        actualArrival: DateTime.parse(json['actualArrival'] as String),
        timingPlanVersion: (json['timingPlanVersion'] as num).toInt(),
        expectedArrival: DateTime.parse(json['expectedArrival'] as String),
        appliedTaMillis: (json['appliedTaMillis'] as num).toInt(),
        varianceMillis: (json['varianceMillis'] as num).toInt(),
        points: (json['points'] as num).toInt(),
        result: json['result'] as String,
        status: json['status'] as String? ?? 'PENDING',
      );
  final String submissionId;
  final int checkpointId;
  final DateTime actualArrival;
  final int timingPlanVersion;
  final DateTime expectedArrival;
  final int appliedTaMillis;
  final int varianceMillis;
  final int points;
  final String result;
  final String status;

  PendingResultSubmission withStatus(String value) => PendingResultSubmission(
    submissionId: submissionId,
    checkpointId: checkpointId,
    actualArrival: actualArrival,
    timingPlanVersion: timingPlanVersion,
    expectedArrival: expectedArrival,
    appliedTaMillis: appliedTaMillis,
    varianceMillis: varianceMillis,
    points: points,
    result: result,
    status: value,
  );
  Map<String, dynamic> toJson() => {
    'submissionId': submissionId,
    'checkpointId': checkpointId,
    'actualArrival': actualArrival.toUtc().toIso8601String(),
    'timingPlanVersion': timingPlanVersion,
    'expectedArrival': expectedArrival.toUtc().toIso8601String(),
    'appliedTaMillis': appliedTaMillis,
    'varianceMillis': varianceMillis,
    'points': points,
    'result': result,
    'status': status,
  };
}
