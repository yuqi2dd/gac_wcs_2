import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const jobList = [
  {
    jobFullName: 'DayOpenBatchRunner',
    status: 'Waiting',
    mode: 'AUTO',
    lastScheduleTime: '2026-03-29 07:30:00',
    nextScheduleTime: '2026-03-30 07:30:00',
    dayStartTime: '07:00',
    dayEndTime: '22:30',
    intervalTime: 30
  },
  {
    jobFullName: 'TaskAssignBatchRunner',
    status: 'Running',
    mode: 'AUTO',
    lastScheduleTime: '2026-03-30 10:00:00',
    nextScheduleTime: '2026-03-30 10:30:00',
    dayStartTime: '07:00',
    dayEndTime: '22:30',
    intervalTime: 30
  }
];

type MockTaskLog = {
  logTime: string;
  message: string;
};

type MockTaskItem = {
  seq: number;
  taskKey: string;
  taskName: string;
  dependentSeq: string;
  status: string;
  startTime: string;
  stopTime: string;
  logs: MockTaskLog[];
};

const taskMap: Record<string, MockTaskItem[]> = {
  DayOpenBatchRunner: [
    {
      seq: 1,
      taskKey: 'CheckBizDate',
      taskName: 'CheckBizDate',
      dependentSeq: '',
      status: 'Stopped',
      startTime: '2026-03-30 07:30:01',
      stopTime: '2026-03-30 07:30:03',
      logs: [{ logTime: '2026-03-30 07:30:01', message: 'Start check business date' }]
    },
    {
      seq: 2,
      taskKey: 'SwitchBusinessDate',
      taskName: 'SwitchBusinessDate',
      dependentSeq: '1',
      status: 'Stopped',
      startTime: '2026-03-30 07:30:03',
      stopTime: '2026-03-30 07:30:05',
      logs: [{ logTime: '2026-03-30 07:30:05', message: 'Switch business date done' }]
    }
  ],
  TaskAssignBatchRunner: [
    {
      seq: 1,
      taskKey: 'LoadCandidateTasks',
      taskName: 'LoadCandidateTasks',
      dependentSeq: '',
      status: 'Running',
      startTime: '2026-03-30 10:00:00',
      stopTime: '',
      logs: [{ logTime: '2026-03-30 10:00:01', message: 'Loading candidate tasks' }]
    },
    {
      seq: 2,
      taskKey: 'DispatchTasks',
      taskName: 'DispatchTasks',
      dependentSeq: '1',
      status: 'Waiting',
      startTime: '',
      stopTime: '',
      logs: []
    }
  ]
};

const queryJobs = http.get(`${localUrl}/batch-monitor/jobs`, ({ request }) => {
  const url = new URL(request.url);
  const bizDate = url.searchParams.get('bizDate');
  const filteredJobList = !bizDate
    ? jobList
    : jobList.filter(item => item.nextScheduleTime.startsWith(bizDate));

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: filteredJobList
  });
});

const queryTasks = http.get(`${localUrl}/batch-monitor/tasks`, ({ request }) => {
  const url = new URL(request.url);
  const jobFullName = url.searchParams.get('jobFullName') || '';
  const bizDate = url.searchParams.get('bizDate') || '2026-03-30';

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      jobFullName,
      bizDate,
      taskList: taskMap[jobFullName] || []
    }
  });
});

export const batchJobMonitor = [queryJobs, queryTasks];
