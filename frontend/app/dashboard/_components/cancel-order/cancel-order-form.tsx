"use client";

import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import {
  Field,
  FieldDescription,
  FieldGroup,
  FieldLabel,
} from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm } from "react-hook-form";
import { z } from "zod";

const formSchema = z.object({
  orderId: z.number().nullable(),
});

export default function CancelOrderForm() {
  const { control, handleSubmit } = useForm<z.infer<typeof formSchema>>({
    resolver: zodResolver(formSchema),
    defaultValues: {
      orderId: null,
    },
    mode: "onBlur",
  });

  const onSubmit = () => {};

  return (
    <Card className="border-border">
      <CardHeader>
        <CardTitle className="text-xs font-semibold text-muted-foreground uppercase">
          Cancel order
        </CardTitle>

        <CardContent className="px-0 py-3">
          <form id="cancel-order-form" onSubmit={handleSubmit(onSubmit)}>
            <FieldGroup>
              <Controller
                name="orderId"
                control={control}
                render={({ field }) => (
                  <Field>
                    <FieldLabel
                      htmlFor="cancel-order-id"
                      className="text-xs font-medium text-muted-foreground"
                    >
                      Order ID
                    </FieldLabel>
                    <div className="flex gap-2">
                      <Input
                        {...field}
                        value={field.value ?? ""}
                        id="cancel-order-id"
                        type="number"
                        className="border-border bg-secondary text-xs font-normal text-muted-foreground w-60"
                        autoComplete="off"
                      />

                      <Button
                        type="submit"
                        className="px-4 py-2 rounded-md cursor-pointer bg-destructive text-white hover:bg-destructive/90"
                      >
                        Cancel
                      </Button>
                    </div>
                    <FieldDescription className="text-[10px] font-normal text-muted-foreground">
                      <span className="uppercase">Pending</span> only · must own
                      order
                    </FieldDescription>
                  </Field>
                )}
              />
            </FieldGroup>
          </form>
        </CardContent>
      </CardHeader>
    </Card>
  );
}
