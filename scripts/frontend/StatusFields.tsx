import type { ComponentProps } from "react";
import { SelectInput, TextField, useGetList, useRecordContext } from "react-admin";

const useStatuses = () =>
  useGetList("task_statuses", {
    pagination: { page: 1, perPage: 1000 },
    sort: { field: "name", order: "ASC" },
    filter: {},
  });

export const StatusInput = (props: ComponentProps<typeof SelectInput>) => {
  const { data = [], isLoading, error } = useStatuses();
  return (
    <SelectInput
      {...props}
      choices={data}
      optionText="name"
      optionValue="slug"
      isLoading={isLoading}
      helperText={error ? "Unable to load task statuses" : props.helperText}
    />
  );
};

export const StatusField = () => {
  const task = useRecordContext();
  const { data = [] } = useStatuses();
  const status = data.find((item) => item.slug === task?.status);
  return (
    <TextField
      source="status"
      label="Status"
      record={{ status: status?.name ?? task?.status }}
    />
  );
};
